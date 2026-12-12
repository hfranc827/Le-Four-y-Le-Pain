package com.ventacomida.backend.dto.response;

import com.ventacomida.backend.enums.TipoSeleccion;

import java.util.List;

public record GrupoPersonalizacionResponse(
        Long id,
        String nombre,
        String descripcion,
        TipoSeleccion tipoSeleccion,
        boolean obligatorio,
        boolean activo,
        List<OpcionPersonalizacionResponse> opciones
) {
}
