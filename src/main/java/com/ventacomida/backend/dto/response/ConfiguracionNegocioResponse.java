package com.ventacomida.backend.dto.response;

import java.time.LocalDateTime;

public record ConfiguracionNegocioResponse(
        Long id,
        String nombreComercial,
        String logoUrl,
        String telefono,
        String emailContacto,
        String direccion,
        String descripcion,
        LocalDateTime fechaActualizacion
) {
}
