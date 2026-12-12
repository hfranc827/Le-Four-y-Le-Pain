package com.ventacomida.backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ReporteResumenResponse(
        LocalDateTime desde,
        LocalDateTime hasta,
        long totalPedidos,
        long pedidosValidos,
        BigDecimal importeTotalPedidosValidos,
        BigDecimal importePagosSimuladosPagados,
        String notaPagosSimulados,
        List<PedidosPorEstadoResponse> pedidosPorEstado,
        List<ProductoMasVendidoResponse> productosMasVendidos
) {
}
