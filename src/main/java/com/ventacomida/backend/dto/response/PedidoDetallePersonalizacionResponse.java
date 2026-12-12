package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;

public record PedidoDetallePersonalizacionResponse(
        String nombreGrupo,
        String nombreOpcion,
        BigDecimal precioAdicional
) {
}
