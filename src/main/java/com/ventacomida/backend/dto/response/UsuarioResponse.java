package com.ventacomida.backend.dto.response;

import com.ventacomida.backend.enums.RolUsuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nombres,
        String apellidos,
        String email,
        String telefono,
        RolUsuario rol,
        boolean activo,
        LocalDateTime fechaCreacion
) {
}
