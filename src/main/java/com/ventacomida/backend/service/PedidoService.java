package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.ActualizarEstadoPedidoRequest;
import com.ventacomida.backend.dto.request.CrearPedidoRequest;
import com.ventacomida.backend.dto.request.DireccionRequest;
import com.ventacomida.backend.dto.response.DireccionResponse;
import com.ventacomida.backend.dto.response.PedidoDetalleCompletoResponse;
import com.ventacomida.backend.dto.response.PedidoResumenResponse;
import com.ventacomida.backend.entity.*;
import com.ventacomida.backend.enums.EstadoPedido;
import com.ventacomida.backend.enums.ModalidadEntrega;
import com.ventacomida.backend.exception.BadRequestException;
import com.ventacomida.backend.exception.ForbiddenException;
import com.ventacomida.backend.exception.ResourceNotFoundException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.CarritoRepository;
import com.ventacomida.backend.repository.PagoRepository;
import com.ventacomida.backend.repository.PedidoRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PedidoService {

    private static final DateTimeFormatter CODIGO_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final PedidoRepository pedidoRepository;
    private final CarritoRepository carritoRepository;
    private final PagoRepository pagoRepository;
    private final UsuarioService usuarioService;
    private final DireccionService direccionService;
    private final ProductoService productoService;
    private final PersonalizacionService personalizacionService;
    private final PromocionService promocionService;
    private final DtoMapper dtoMapper;

    @Transactional
    public PedidoDetalleCompletoResponse crearDesdeCarrito(Long usuarioId, CrearPedidoRequest request) {
        Usuario usuario = usuarioService.buscarUsuarioPorId(usuarioId);
        Carrito carrito = carritoRepository.findWithItemsByUsuarioId(usuarioId)
                .orElseThrow(() -> new BadRequestException("El carrito está vacío"));

        if (carrito.getItems().isEmpty()) {
            throw new BadRequestException("El carrito debe contener al menos un producto para generar un pedido");
        }

        DatosEntrega entrega = resolverDatosEntrega(usuarioId, request);

        Pedido pedido = Pedido.builder()
                .codigoPedido(generarCodigoUnico())
                .usuario(usuario)
                .modalidadEntrega(request.modalidadEntrega())
                .direccionEntrega(entrega.direccion())
                .referenciaEntrega(entrega.referencia())
                .estado(EstadoPedido.PENDIENTE_CONFIRMACION)
                .observaciones(request.observaciones() != null ? request.observaciones().trim() : null)
                .subtotal(BigDecimal.ZERO)
                .descuento(BigDecimal.ZERO)
                .total(BigDecimal.ZERO)
                .build();

        BigDecimal subtotalPedido = BigDecimal.ZERO;

        for (CarritoItem item : carrito.getItems()) {
            Producto producto = productoService.buscarConDetallesPorId(item.getProducto().getId());
            if (!producto.isActivo() || !producto.getCategoria().isActiva() || !producto.isDisponible()) {
                throw new BadRequestException("El producto '" + producto.getNombre() + "' ya no está disponible para la venta");
            }

            Set<Long> opcionIds = item.getOpcionesSeleccionadas().stream()
                    .map(OpcionPersonalizacion::getId)
                    .collect(java.util.stream.Collectors.toSet());
            Set<OpcionPersonalizacion> opcionesValidadas = personalizacionService.validarOpcionesParaProducto(producto, opcionIds);

            BigDecimal adicionalUnit = opcionesValidadas.stream()
                    .map(OpcionPersonalizacion::getPrecioAdicional)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal subtotalItem = producto.getPrecio()
                    .add(adicionalUnit)
                    .multiply(BigDecimal.valueOf(item.getCantidad()));

            PedidoDetalle detalle = PedidoDetalle.builder()
                    .pedido(pedido)
                    .producto(producto)
                    .nombreProducto(producto.getNombre())
                    .precioUnitarioBase(producto.getPrecio())
                    .cantidad(item.getCantidad())
                    .observaciones(item.getObservaciones())
                    .subtotal(subtotalItem)
                    .build();

            for (OpcionPersonalizacion opcion : opcionesValidadas) {
                PedidoDetallePersonalizacion snapshotPers = PedidoDetallePersonalizacion.builder()
                        .pedidoDetalle(detalle)
                        .nombreGrupo(opcion.getGrupo().getNombre())
                        .nombreOpcion(opcion.getNombre())
                        .precioAdicional(opcion.getPrecioAdicional())
                        .build();
                detalle.getPersonalizaciones().add(snapshotPers);
            }

            pedido.getDetalles().add(detalle);
            subtotalPedido = subtotalPedido.add(subtotalItem);
        }

        boolean exigirCodigo = request.codigoPromocion() != null && !request.codigoPromocion().isBlank();
        PromocionService.ResultadoPromocion promoResult = promocionService.evaluarParaCarrito(
                request.codigoPromocion(), carrito.getItems(), subtotalPedido, exigirCodigo
        );

        BigDecimal descuento = promoResult.descuento();
        BigDecimal total = subtotalPedido.subtract(descuento).max(BigDecimal.ZERO);

        pedido.setSubtotal(subtotalPedido);
        pedido.setDescuento(descuento);
        pedido.setTotal(total);
        if (promoResult.promocion() != null) {
            pedido.setPromocion(promoResult.promocion());
            pedido.setCodigoPromocionAplicado(promoResult.promocion().getCodigo());
            pedido.setNombrePromocionAplicada(promoResult.promocion().getNombre());
        }

        PedidoHistorialEstado historialInicial = PedidoHistorialEstado.builder()
                .pedido(pedido)
                .estadoAnterior(null)
                .estadoNuevo(EstadoPedido.PENDIENTE_CONFIRMACION)
                .cambiadoPor(usuario)
                .comentario("Pedido generado por el cliente")
                .build();
        pedido.getHistorialEstados().add(historialInicial);

        Pedido guardado = pedidoRepository.save(pedido);

        carrito.getItems().clear();
        carritoRepository.save(carrito);

        log.info("Pedido {} creado por usuario id={} con total={}", guardado.getCodigoPedido(), usuarioId, total);
        return dtoMapper.toPedidoDetalleCompleto(guardado, List.of());
    }

    @Transactional(readOnly = true)
    public List<PedidoResumenResponse> listarMisPedidos(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId).stream()
                .map(p -> dtoMapper.toPedidoResumen(p, pagoRepository.findByPedidoIdOrderByFechaPagoDesc(p.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoDetalleCompletoResponse obtenerMiPedido(Long usuarioId, Long pedidoId) {
        Pedido pedido = buscarConDetallesPorId(pedidoId);
        if (!pedido.getUsuario().getId().equals(usuarioId)) {
            throw new ForbiddenException("No tiene permiso para consultar este pedido");
        }
        return dtoMapper.toPedidoDetalleCompleto(pedido, pagoRepository.findByPedidoIdOrderByFechaPagoDesc(pedidoId));
    }

    @Transactional(readOnly = true)
    public Page<PedidoResumenResponse> listarPedidosAdmin(
            EstadoPedido estado,
            LocalDateTime desde,
            LocalDateTime hasta,
            Long clienteId,
            Pageable pageable
    ) {
        Specification<Pedido> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (estado != null) {
                predicates.add(cb.equal(root.get("estado"), estado));
            }
            if (desde != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("fechaCreacion"), desde));
            }
            if (hasta != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("fechaCreacion"), hasta));
            }
            if (clienteId != null) {
                predicates.add(cb.equal(root.get("usuario").get("id"), clienteId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return pedidoRepository.findAll(spec, pageable)
                .map(p -> dtoMapper.toPedidoResumen(p, pagoRepository.findByPedidoIdOrderByFechaPagoDesc(p.getId())));
    }

    @Transactional(readOnly = true)
    public List<PedidoResumenResponse> listarPedidosDeClienteAdmin(Long clienteId) {
        usuarioService.obtenerClientePorId(clienteId);
        return listarMisPedidos(clienteId);
    }

    @Transactional(readOnly = true)
    public PedidoDetalleCompletoResponse obtenerPedidoAdmin(Long pedidoId) {
        Pedido pedido = buscarConDetallesPorId(pedidoId);
        return dtoMapper.toPedidoDetalleCompleto(pedido, pagoRepository.findByPedidoIdOrderByFechaPagoDesc(pedidoId));
    }

    @Transactional
    public PedidoDetalleCompletoResponse actualizarEstado(Long pedidoId, Long adminUsuarioId, ActualizarEstadoPedidoRequest request) {
        Pedido pedido = buscarConDetallesPorId(pedidoId);
        Usuario admin = usuarioService.buscarUsuarioPorId(adminUsuarioId);

        EstadoPedido actual = pedido.getEstado();
        EstadoPedido nuevo = request.estado();

        if (!actual.puedeTransicionarA(nuevo, pedido.getModalidadEntrega())) {
            throw new BadRequestException(
                    "Transición de estado no permitida: de " + actual + " a " + nuevo
                            + " para modalidad " + pedido.getModalidadEntrega()
            );
        }

        pedido.setEstado(nuevo);
        PedidoHistorialEstado registro = PedidoHistorialEstado.builder()
                .pedido(pedido)
                .estadoAnterior(actual)
                .estadoNuevo(nuevo)
                .cambiadoPor(admin)
                .comentario(request.comentario() != null ? request.comentario().trim() : null)
                .build();
        pedido.getHistorialEstados().add(registro);

        Pedido guardado = pedidoRepository.save(pedido);
        log.info("Pedido {} cambió estado {} -> {} por admin id={}", guardado.getCodigoPedido(), actual, nuevo, adminUsuarioId);
        return dtoMapper.toPedidoDetalleCompleto(guardado, pagoRepository.findByPedidoIdOrderByFechaPagoDesc(pedidoId));
    }

    public Pedido buscarConDetallesPorId(Long pedidoId) {
        return pedidoRepository.findWithDetallesById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado"));
    }

    private DatosEntrega resolverDatosEntrega(Long usuarioId, CrearPedidoRequest request) {
        if (request.modalidadEntrega() == ModalidadEntrega.RECOJO_LOCAL) {
            return new DatosEntrega(null, null);
        }

        if (request.direccionId() != null) {
            Direccion dir = direccionService.buscarDireccionActivaDeUsuario(usuarioId, request.direccionId());
            return new DatosEntrega(dir.getDireccionCompleta(), dir.getReferencia());
        }

        if (request.direccionCompleta() == null || request.direccionCompleta().isBlank()) {
            throw new BadRequestException("Para entregas por delivery debe seleccionar una dirección guardada o ingresar una dirección");
        }

        String direccionTexto = request.direccionCompleta().trim();
        String referenciaTexto = request.referenciaEntrega() != null ? request.referenciaEntrega().trim() : null;

        if (request.guardarDireccion()) {
            DireccionResponse guardada = direccionService.crearDireccion(
                    usuarioId,
                    new DireccionRequest(request.aliasDireccion(), direccionTexto, referenciaTexto, false)
            );
            return new DatosEntrega(guardada.direccionCompleta(), guardada.referencia());
        }

        return new DatosEntrega(direccionTexto, referenciaTexto);
    }

    private String generarCodigoUnico() {
        String fecha = LocalDate.now().format(CODIGO_DATE_FMT);
        String codigo;
        do {
            String sufijo = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            codigo = "PED-" + fecha + "-" + sufijo;
        } while (pedidoRepository.existsByCodigoPedido(codigo));
        return codigo;
    }

    private record DatosEntrega(String direccion, String referencia) {
    }
}
