package com.ventacomida.backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record OpcionPersonalizacionRequest(
        @NotBlank(message = "El nombre de la opción es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String nombre,

        @NotNull(message = "El precio adicional es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio adicional no puede ser negativo")
        BigDecimal precioAdicional,

        Boolean activo
) {
}
