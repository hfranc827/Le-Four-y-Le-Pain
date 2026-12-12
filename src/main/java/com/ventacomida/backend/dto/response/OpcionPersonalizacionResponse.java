package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;

public record OpcionPersonalizacionResponse(
        Long id,
        String nombre,
        BigDecimal precioAdicional,
        boolean activo
) {
}
