package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;

public record ProductoResumenResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String imagenUrl,
        boolean disponible,
        boolean activo,
        boolean destacado,
        Long categoriaId,
        String categoriaNombre
) {
}
