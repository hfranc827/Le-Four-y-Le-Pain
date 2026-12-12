package com.ventacomida.backend.mapper;

import com.ventacomida.backend.dto.response.*;
import com.ventacomida.backend.entity.*;
import com.ventacomida.backend.enums.EstadoPago;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DtoMapper {

    public UsuarioResponse toUsuarioResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombres(),
                usuario.getApellidos(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getRol(),
                usuario.isActivo(),
                usuario.getFechaCreacion()
        );
    }

    public DireccionResponse toDireccionResponse(Direccion direccion) {
        return new DireccionResponse(
                direccion.getId(),
                direccion.getAlias(),
                direccion.getDireccionCompleta(),
                direccion.getReferencia(),
                direccion.isPrincipal()
        );
    }

    public CategoriaResponse toCategoriaResponse(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion(),
                categoria.isActiva()
        );
    }

    public OpcionPersonalizacionResponse toOpcionResponse(OpcionPersonalizacion opcion) {
        return new OpcionPersonalizacionResponse(
                opcion.getId(),
                opcion.getNombre(),
                opcion.getPrecioAdicional(),
                opcion.isActivo()
        );
    }

    public GrupoPersonalizacionResponse toGrupoResponse(GrupoPersonalizacion grupo, boolean soloOpcionesActivas) {
        List<OpcionPersonalizacionResponse> opciones = grupo.getOpciones().stream()
                .filter(op -> !soloOpcionesActivas || op.isActivo())
                .sorted(Comparator.comparing(OpcionPersonalizacion::getNombre))
                .map(this::toOpcionResponse)
                .toList();

        return new GrupoPersonalizacionResponse(
                grupo.getId(),
                grupo.getNombre(),
                grupo.getDescripcion(),
                grupo.getTipoSeleccion(),
                grupo.isObligatorio(),
                grupo.isActivo(),
                opciones
        );
    }

    public ProductoResumenResponse toProductoResumen(Producto producto) {
        return new ProductoResumenResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getImagenUrl(),
                producto.isDisponible(),
                producto.isActivo(),
                producto.isDestacado(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre()
        );
    }

    public ProductoDetalleResponse toProductoDetalle(Producto producto, boolean soloOpcionesActivas) {
        List<GrupoPersonalizacionResponse> grupos = producto.getGruposPersonalizacion().stream()
                .filter(g -> !soloOpcionesActivas || g.isActivo())
                .sorted(Comparator.comparing(GrupoPersonalizacion::getNombre))
                .map(g -> toGrupoResponse(g, soloOpcionesActivas))
                .toList();

        return new ProductoDetalleResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getImagenUrl(),
                producto.isDisponible(),
                producto.isActivo(),
                producto.isDestacado(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre(),
                grupos
        );
    }

    public PromocionResponse toPromocionResponse(Promocion promocion) {
        LocalDateTime ahora = LocalDateTime.now();
        boolean vigente = promocion.isActiva()
                && !ahora.isBefore(promocion.getFechaInicio())
                && !ahora.isAfter(promocion.getFechaFin());

        Set<Long> productoIds = promocion.getProductosAplicables().stream()
                .map(Producto::getId)
                .collect(Collectors.toSet());
        Set<Long> categoriaIds = promocion.getCategoriasAplicables().stream()
                .map(Categoria::getId)
                .collect(Collectors.toSet());

        return new PromocionResponse(
                promocion.getId(),
                promocion.getNombre(),
                promocion.getDescripcion(),
                promocion.getCodigo(),
                promocion.getTipoDescuento(),
                promocion.getValorDescuento(),
                promocion.getMontoMinimo(),
                promocion.getFechaInicio(),
                promocion.getFechaFin(),
                promocion.isActiva(),
                vigente,
                productoIds,
                categoriaIds
        );
    }

    public PagoResponse toPagoResponse(Pago pago) {
        return new PagoResponse(
                pago.getId(),
                pago.getPedido().getId(),
                pago.getPedido().getCodigoPedido(),
                pago.getMonto(),
                pago.getMetodoPago(),
                pago.getEstado(),
                pago.isEsSimulado(),
                pago.getProveedor(),
                pago.getReferenciaExterna(),
                pago.getResultadoSimulacion(),
                pago.getFechaPago()
        );
    }

    public PedidoResumenResponse toPedidoResumen(Pedido pedido, List<Pago> pagos) {
        EstadoPago estadoPago = resolverEstadoPagoResumen(pagos);
        return new PedidoResumenResponse(
                pedido.getId(),
                pedido.getCodigoPedido(),
                pedido.getUsuario().getId(),
                pedido.getUsuario().getNombres() + " " + pedido.getUsuario().getApellidos(),
                pedido.getModalidadEntrega(),
                pedido.getEstado(),
                pedido.getSubtotal(),
                pedido.getDescuento(),
                pedido.getTotal(),
                estadoPago,
                pedido.getFechaCreacion()
        );
    }

    public PedidoDetalleCompletoResponse toPedidoDetalleCompleto(Pedido pedido, List<Pago> pagos) {
        List<PedidoDetalleResponse> detalles = pedido.getDetalles().stream()
                .map(det -> new PedidoDetalleResponse(
                        det.getId(),
                        det.getProducto() != null ? det.getProducto().getId() : null,
                        det.getNombreProducto(),
                        det.getPrecioUnitarioBase(),
                        det.getCantidad(),
                        det.getObservaciones(),
                        det.getSubtotal(),
                        det.getPersonalizaciones().stream()
                                .map(p -> new PedidoDetallePersonalizacionResponse(
                                        p.getNombreGrupo(),
                                        p.getNombreOpcion(),
                                        p.getPrecioAdicional()
                                ))
                                .toList()
                ))
                .toList();

        List<PedidoHistorialEstadoResponse> historial = pedido.getHistorialEstados().stream()
                .map(h -> new PedidoHistorialEstadoResponse(
                        h.getEstadoAnterior(),
                        h.getEstadoNuevo(),
                        h.getCambiadoPor().getNombres() + " " + h.getCambiadoPor().getApellidos(),
                        h.getComentario(),
                        h.getFechaCambio()
                ))
                .toList();

        List<PagoResponse> pagosResp = pagos.stream()
                .map(this::toPagoResponse)
                .toList();

        return new PedidoDetalleCompletoResponse(
                pedido.getId(),
                pedido.getCodigoPedido(),
                pedido.getUsuario().getId(),
                pedido.getUsuario().getNombres() + " " + pedido.getUsuario().getApellidos(),
                pedido.getUsuario().getEmail(),
                pedido.getUsuario().getTelefono(),
                pedido.getModalidadEntrega(),
                pedido.getDireccionEntrega(),
                pedido.getReferenciaEntrega(),
                pedido.getEstado(),
                pedido.getSubtotal(),
                pedido.getDescuento(),
                pedido.getTotal(),
                pedido.getCodigoPromocionAplicado(),
                pedido.getNombrePromocionAplicada(),
                pedido.getObservaciones(),
                pedido.getFechaCreacion(),
                pedido.getFechaActualizacion(),
                detalles,
                historial,
                pagosResp
        );
    }

    public ConfiguracionNegocioResponse toConfiguracionResponse(ConfiguracionNegocio config) {
        return new ConfiguracionNegocioResponse(
                config.getId(),
                config.getNombreComercial(),
                config.getLogoUrl(),
                config.getTelefono(),
                config.getEmailContacto(),
                config.getDireccion(),
                config.getDescripcion(),
                config.getFechaActualizacion()
        );
    }

    private EstadoPago resolverEstadoPagoResumen(List<Pago> pagos) {
        if (pagos == null || pagos.isEmpty()) {
            return EstadoPago.PENDIENTE;
        }
        if (pagos.stream().anyMatch(p -> p.getEstado() == EstadoPago.PAGADO)) {
            return EstadoPago.PAGADO;
        }
        return pagos.get(0).getEstado();
    }
}
