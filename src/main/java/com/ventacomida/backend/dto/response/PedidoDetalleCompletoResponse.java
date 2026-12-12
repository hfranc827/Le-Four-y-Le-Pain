package com.ventacomida.backend.dto.response;

import com.ventacomida.backend.enums.EstadoPedido;
import com.ventacomida.backend.enums.ModalidadEntrega;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoDetalleCompletoResponse(
        Long id,
        String codigoPedido,
        Long usuarioId,
        String clienteNombre,
        String clienteEmail,
        String clienteTelefono,
        ModalidadEntrega modalidadEntrega,
        String direccionEntrega,
        String referenciaEntrega,
        EstadoPedido estado,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal total,
        String codigoPromocionAplicado,
        String nombrePromocionAplicada,
        String observaciones,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion,
        List<PedidoDetalleResponse> detalles,
        List<PedidoHistorialEstadoResponse> historialEstados,
        List<PagoResponse> pagos
) {
}
