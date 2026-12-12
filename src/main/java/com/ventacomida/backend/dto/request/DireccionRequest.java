package com.ventacomida.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DireccionRequest(
        @Size(max = 60, message = "El alias no puede exceder 60 caracteres")
        String alias,

        @NotBlank(message = "La dirección completa es obligatoria")
        @Size(max = 255, message = "La dirección completa no puede exceder 255 caracteres")
        String direccionCompleta,

        @Size(max = 255, message = "La referencia no puede exceder 255 caracteres")
        String referencia,

        boolean principal
) {
}
