package com.ventacomida.backend.dto.request;

import com.ventacomida.backend.enums.MetodoPago;
import jakarta.validation.constraints.NotNull;

public record IniciarPagoSimuladoRequest(
        @NotNull(message = "El pedido es obligatorio")
        Long pedidoId,

        @NotNull(message = "El método de pago simulado es obligatorio")
        MetodoPago metodoPago
) {
}
