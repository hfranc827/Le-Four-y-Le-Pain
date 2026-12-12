package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ProductoDetalleResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String imagenUrl,
        boolean disponible,
        boolean activo,
        boolean destacado,
        Long categoriaId,
        String categoriaNombre,
        List<GrupoPersonalizacionResponse> gruposPersonalizacion
) {
}
