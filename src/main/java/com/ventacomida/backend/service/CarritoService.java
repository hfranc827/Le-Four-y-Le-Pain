package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.CarritoItemRequest;
import com.ventacomida.backend.dto.response.*;
import com.ventacomida.backend.entity.*;
import com.ventacomida.backend.exception.BadRequestException;
import com.ventacomida.backend.exception.ResourceNotFoundException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.CarritoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final PersonalizacionService personalizacionService;
    private final PromocionService promocionService;
    private final DtoMapper dtoMapper;

    @Transactional
    public CarritoResponse consultarCarrito(Long usuarioId, String codigoPromocion) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId);
        return construirCarritoResponse(carrito, codigoPromocion);
    }

    @Transactional
    public CarritoResponse agregarItem(Long usuarioId, CarritoItemRequest request) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId);
        Producto producto = productoService.buscarConDetallesPorId(request.productoId());

        validarProductoDisponible(producto);
        Set<OpcionPersonalizacion> opciones = personalizacionService.validarOpcionesParaProducto(producto, request.opcionIds());
        String obsNormalizada = normalizarObservaciones(request.observaciones());

        Optional<CarritoItem> existente = buscarItemEquivalente(carrito, producto.getId(), opciones, obsNormalizada);
        if (existente.isPresent()) {
            CarritoItem item = existente.get();
            item.setCantidad(item.getCantidad() + request.cantidad());
        } else {
            CarritoItem nuevo = CarritoItem.builder()
                    .carrito(carrito)
                    .producto(producto)
                    .cantidad(request.cantidad())
                    .observaciones(obsNormalizada)
                    .opcionesSeleccionadas(opciones)
                    .build();
            carrito.getItems().add(nuevo);
        }

        Carrito guardado = carritoRepository.save(carrito);
        return construirCarritoResponse(guardado, null);
    }

    @Transactional
    public CarritoResponse actualizarCantidad(Long usuarioId, Long itemId, int cantidad) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId);
        CarritoItem item = buscarItemEnCarrito(carrito, itemId);
        validarProductoDisponible(item.getProducto());
        item.setCantidad(cantidad);
        Carrito guardado = carritoRepository.save(carrito);
        return construirCarritoResponse(guardado, null);
    }

    @Transactional
    public CarritoResponse eliminarItem(Long usuarioId, Long itemId) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId);
        CarritoItem item = buscarItemEnCarrito(carrito, itemId);
        carrito.getItems().remove(item);
        Carrito guardado = carritoRepository.save(carrito);
        return construirCarritoResponse(guardado, null);
    }

    @Transactional
    public void vaciarCarrito(Long usuarioId) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId);
        carrito.getItems().clear();
        carritoRepository.save(carrito);
    }

    @Transactional(readOnly = true)
    public PromocionEvaluacionResponse validarPromocionEnCarrito(Long usuarioId, String codigo) {
        Carrito carrito = carritoRepository.findWithItemsByUsuarioId(usuarioId)
                .orElseThrow(() -> new BadRequestException("El carrito está vacío"));
        if (carrito.getItems().isEmpty()) {
            throw new BadRequestException("El carrito está vacío");
        }
        BigDecimal subtotal = calcularSubtotalItems(carrito.getItems());
        return promocionService.validarCodigoParaVista(codigo, carrito.getItems(), subtotal);
    }

    public Carrito obtenerOCrearCarrito(Long usuarioId) {
        return carritoRepository.findWithItemsByUsuarioId(usuarioId)
                .orElseGet(() -> {
                    Usuario usuario = usuarioService.buscarUsuarioPorId(usuarioId);
                    Carrito nuevo = Carrito.builder().usuario(usuario).build();
                    return carritoRepository.save(nuevo);
                });
    }

    private CarritoResponse construirCarritoResponse(Carrito carrito, String codigoPromocion) {
        List<CarritoItemResponse> itemResponses = new ArrayList<>();
        List<String> advertencias = new ArrayList<>();
        int totalProductos = 0;
        BigDecimal subtotal = BigDecimal.ZERO;

        for (CarritoItem item : carrito.getItems()) {
            Producto producto = item.getProducto();
            if (!producto.isActivo() || !producto.getCategoria().isActiva()) {
                advertencias.add("El producto '" + producto.getNombre() + "' ya no está disponible en el catálogo.");
            } else if (!producto.isDisponible()) {
                advertencias.add("El producto '" + producto.getNombre() + "' se encuentra agotado.");
            }

            List<CarritoItemPersonalizacionResponse> personalizaciones = item.getOpcionesSeleccionadas().stream()
                    .sorted(Comparator.comparing(OpcionPersonalizacion::getNombre))
                    .map(op -> new CarritoItemPersonalizacionResponse(
                            op.getId(),
                            op.getGrupo().getNombre(),
                            op.getNombre(),
                            op.getPrecioAdicional()
                    ))
                    .toList();

            BigDecimal precioAdicionalUnit = item.getOpcionesSeleccionadas().stream()
                    .map(OpcionPersonalizacion::getPrecioAdicional)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal precioFinalUnit = producto.getPrecio().add(precioAdicionalUnit);
            BigDecimal itemSubtotal = precioFinalUnit.multiply(BigDecimal.valueOf(item.getCantidad()));

            totalProductos += item.getCantidad();
            subtotal = subtotal.add(itemSubtotal);

            itemResponses.add(new CarritoItemResponse(
                    item.getId(),
                    producto.getId(),
                    producto.getNombre(),
                    producto.getImagenUrl(),
                    producto.isDisponible(),
                    producto.isActivo(),
                    producto.getPrecio(),
                    precioAdicionalUnit,
                    precioFinalUnit,
                    item.getCantidad(),
                    itemSubtotal,
                    item.getObservaciones(),
                    personalizaciones
            ));
        }

        PromocionService.ResultadoPromocion promoResult = promocionService.evaluarParaCarrito(
                codigoPromocion, carrito.getItems(), subtotal, codigoPromocion != null && !codigoPromocion.isBlank()
        );
        BigDecimal descuento = promoResult.descuento();
        BigDecimal total = subtotal.subtract(descuento).max(BigDecimal.ZERO);

        PromocionResponse promoResponse = promoResult.promocion() != null
                ? dtoMapper.toPromocionResponse(promoResult.promocion())
                : null;

        return new CarritoResponse(
                carrito.getId(),
                itemResponses,
                totalProductos,
                subtotal,
                promoResponse,
                descuento,
                total,
                advertencias
        );
    }

    private BigDecimal calcularSubtotalItems(Collection<CarritoItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (CarritoItem item : items) {
            BigDecimal adicional = item.getOpcionesSeleccionadas().stream()
                    .map(OpcionPersonalizacion::getPrecioAdicional)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            total = total.add(item.getProducto().getPrecio().add(adicional)
                    .multiply(BigDecimal.valueOf(item.getCantidad())));
        }
        return total;
    }

    private void validarProductoDisponible(Producto producto) {
        if (!producto.isActivo() || !producto.getCategoria().isActiva()) {
            throw new BadRequestException("El producto '" + producto.getNombre() + "' no está activo");
        }
        if (!producto.isDisponible()) {
            throw new BadRequestException("El producto '" + producto.getNombre() + "' se encuentra agotado");
        }
    }

    private Optional<CarritoItem> buscarItemEquivalente(
            Carrito carrito,
            Long productoId,
            Set<OpcionPersonalizacion> opciones,
            String observaciones
    ) {
        Set<Long> targetOptionIds = opciones.stream().map(OpcionPersonalizacion::getId).collect(Collectors.toSet());
        return carrito.getItems().stream()
                .filter(i -> i.getProducto().getId().equals(productoId))
                .filter(i -> Objects.equals(normalizarObservaciones(i.getObservaciones()), observaciones))
                .filter(i -> i.getOpcionesSeleccionadas().stream().map(OpcionPersonalizacion::getId).collect(Collectors.toSet()).equals(targetOptionIds))
                .findFirst();
    }

    private CarritoItem buscarItemEnCarrito(Carrito carrito, Long itemId) {
        return carrito.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("El ítem no existe en el carrito"));
    }

    private String normalizarObservaciones(String obs) {
        if (obs == null || obs.isBlank()) {
            return null;
        }
        return obs.trim();
    }
}
