package com.ventacomida.backend.dto.response;

import com.ventacomida.backend.enums.EstadoPedido;

import java.time.LocalDateTime;

public record PedidoHistorialEstadoResponse(
        EstadoPedido estadoAnterior,
        EstadoPedido estadoNuevo,
        String cambiadoPor,
        String comentario,
        LocalDateTime fechaCambio
) {
}
