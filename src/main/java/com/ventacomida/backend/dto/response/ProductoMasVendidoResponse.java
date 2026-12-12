package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;

public record ProductoMasVendidoResponse(
        Long productoId,
        String nombreProducto,
        long unidadesVendidas,
        BigDecimal importeGenerado
) {
}
