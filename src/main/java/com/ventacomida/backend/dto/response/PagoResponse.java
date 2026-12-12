package com.ventacomida.backend.dto.response;

import com.ventacomida.backend.enums.EstadoPago;
import com.ventacomida.backend.enums.MetodoPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse(
        Long id,
        Long pedidoId,
        String codigoPedido,
        BigDecimal monto,
        MetodoPago metodoPago,
        EstadoPago estado,
        boolean esSimulado,
        String proveedor,
        String referenciaExterna,
        String resultadoSimulacion,
        LocalDateTime fechaPago
) {
}
