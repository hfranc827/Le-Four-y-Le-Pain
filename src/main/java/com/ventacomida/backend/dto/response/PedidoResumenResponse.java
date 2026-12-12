package com.ventacomida.backend.dto.response;

import com.ventacomida.backend.enums.EstadoPago;
import com.ventacomida.backend.enums.EstadoPedido;
import com.ventacomida.backend.enums.ModalidadEntrega;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoResumenResponse(
        Long id,
        String codigoPedido,
        Long usuarioId,
        String clienteNombre,
        ModalidadEntrega modalidadEntrega,
        EstadoPedido estado,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal total,
        EstadoPago estadoPago,
        LocalDateTime fechaCreacion
) {
}
