package com.ventacomida.backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CarritoItemRequest(
        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        @Min(value = 1, message = "La cantidad mínima es 1")
        int cantidad,

        Set<Long> opcionIds,

        @Size(max = 300, message = "Las observaciones no pueden exceder 300 caracteres")
        String observaciones
) {
}
