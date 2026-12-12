package com.ventacomida.backend.dto.request;

import com.ventacomida.backend.enums.TipoSeleccion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GrupoPersonalizacionRequest(
        @NotBlank(message = "El nombre del grupo es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String nombre,

        @Size(max = 255, message = "La descripción no puede exceder 255 caracteres")
        String descripcion,

        @NotNull(message = "El tipo de selección es obligatorio")
        TipoSeleccion tipoSeleccion,

        boolean obligatorio,
        Boolean activo
) {
}
