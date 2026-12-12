package com.ventacomida.backend.dto.request;

import com.ventacomida.backend.enums.EstadoPedido;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActualizarEstadoPedidoRequest(
        @NotNull(message = "El nuevo estado es obligatorio")
        EstadoPedido estado,

        @Size(max = 255, message = "El comentario no puede exceder 255 caracteres")
        String comentario
) {
}
