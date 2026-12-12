package com.ventacomida.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfiguracionNegocioRequest(
        @NotBlank(message = "El nombre comercial es obligatorio")
        @Size(max = 120, message = "El nombre comercial no puede exceder 120 caracteres")
        String nombreComercial,

        @Size(max = 500, message = "La URL del logotipo no puede exceder 500 caracteres")
        String logoUrl,

        @Size(max = 30, message = "El teléfono no puede exceder 30 caracteres")
        String telefono,

        @Email(message = "El correo de contacto tiene formato inválido")
        @Size(max = 150, message = "El correo de contacto no puede exceder 150 caracteres")
        String emailContacto,

        @Size(max = 255, message = "La dirección no puede exceder 255 caracteres")
        String direccion,

        @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
        String descripcion
) {
}
