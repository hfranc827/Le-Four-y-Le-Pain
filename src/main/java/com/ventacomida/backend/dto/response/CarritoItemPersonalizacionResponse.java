package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;

public record CarritoItemPersonalizacionResponse(
        Long opcionId,
        String nombreGrupo,
        String nombreOpcion,
        BigDecimal precioAdicional
) {
}
