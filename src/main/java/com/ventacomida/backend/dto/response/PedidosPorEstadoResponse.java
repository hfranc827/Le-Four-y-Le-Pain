package com.ventacomida.backend.dto.response;

import com.ventacomida.backend.enums.EstadoPedido;

public record PedidosPorEstadoResponse(
        EstadoPedido estado,
        long cantidad
) {
}
