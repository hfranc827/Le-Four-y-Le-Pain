package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CarritoItemResponse(
        Long id,
        Long productoId,
        String nombreProducto,
        String imagenUrl,
        boolean disponible,
        boolean activo,
        BigDecimal precioBaseUnitario,
        BigDecimal precioPersonalizacionesUnitario,
        BigDecimal precioFinalUnitario,
        int cantidad,
        BigDecimal subtotal,
        String observaciones,
        List<CarritoItemPersonalizacionResponse> personalizaciones
) {
}
