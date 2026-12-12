package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;

public record PromocionEvaluacionResponse(
        boolean valida,
        PromocionResponse promocion,
        BigDecimal descuentoCalculado,
        String mensaje
) {
}
