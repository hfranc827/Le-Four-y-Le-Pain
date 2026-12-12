package com.ventacomida.backend.dto.response;

public record DireccionResponse(
        Long id,
        String alias,
        String direccionCompleta,
        String referencia,
        boolean principal
) {
}
