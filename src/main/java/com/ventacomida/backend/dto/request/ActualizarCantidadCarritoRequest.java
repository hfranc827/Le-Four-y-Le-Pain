package com.ventacomida.backend.dto.request;

import jakarta.validation.constraints.Min;

public record ActualizarCantidadCarritoRequest(
        @Min(value = 1, message = "La cantidad mínima es 1")
        int cantidad
) {
}
