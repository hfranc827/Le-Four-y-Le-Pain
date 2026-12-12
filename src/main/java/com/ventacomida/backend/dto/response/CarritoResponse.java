package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CarritoResponse(
        Long id,
        List<CarritoItemResponse> items,
        int cantidadTotalProductos,
        BigDecimal subtotal,
        PromocionResponse promocionAplicada,
        BigDecimal descuento,
        BigDecimal total,
        List<String> advertencias
) {
}
