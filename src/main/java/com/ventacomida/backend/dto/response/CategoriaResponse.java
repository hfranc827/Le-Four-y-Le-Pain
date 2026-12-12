package com.ventacomida.backend.dto.response;

public record CategoriaResponse(
        Long id,
        String nombre,
        String descripcion,
        boolean activa
) {
}
