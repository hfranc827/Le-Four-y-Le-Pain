package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record PedidoDetalleResponse(
        Long id,
        Long productoId,
        String nombreProducto,
        BigDecimal precioUnitarioBase,
        int cantidad,
        String observaciones,
        BigDecimal subtotal,
        List<PedidoDetallePersonalizacionResponse> personalizaciones
) {
}
