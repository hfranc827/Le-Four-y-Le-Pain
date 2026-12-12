package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.response.PedidosPorEstadoResponse;
import com.ventacomida.backend.dto.response.ProductoMasVendidoResponse;
import com.ventacomida.backend.dto.response.ReporteResumenResponse;
import com.ventacomida.backend.enums.EstadoPago;
import com.ventacomida.backend.enums.EstadoPedido;
import com.ventacomida.backend.exception.BadRequestException;
import com.ventacomida.backend.repository.PagoRepository;
import com.ventacomida.backend.repository.PedidoDetalleRepository;
import com.ventacomida.backend.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private static final String NOTA_PAGOS_SIMULADOS =
            "Los importes de pagos corresponden a registros simulados de prueba y no representan ingresos financieros reales.";

    private final PedidoRepository pedidoRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)
    public ReporteResumenResponse obtenerResumen(LocalDateTime desde, LocalDateTime hasta, int limiteTopProductos) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new BadRequestException("La fecha 'hasta' no puede ser anterior a 'desde'");
        }
        int limite = Math.max(1, Math.min(limiteTopProductos, 50));

        long totalPedidos = pedidoRepository.contarTodosEnRango(desde, hasta);

        List<Object[]> resumenValidos = pedidoRepository.obtenerResumenPedidosValidos(EstadoPedido.CANCELADO, desde, hasta);
        long pedidosValidos = 0L;
        BigDecimal importeTotalPedidosValidos = BigDecimal.ZERO;
        if (!resumenValidos.isEmpty() && resumenValidos.get(0) != null) {
            Object[] row = resumenValidos.get(0);
            pedidosValidos = row[0] != null ? ((Number) row[0]).longValue() : 0L;
            importeTotalPedidosValidos = row[1] != null ? (BigDecimal) row[1] : BigDecimal.ZERO;
        }

        BigDecimal importePagosSimulados = pagoRepository.sumarMontoPorEstadoYFechas(EstadoPago.PAGADO, desde, hasta);
        if (importePagosSimulados == null) {
            importePagosSimulados = BigDecimal.ZERO;
        }

        List<PedidosPorEstadoResponse> porEstado = pedidoRepository.contarPorEstado(desde, hasta).stream()
                .map(row -> new PedidosPorEstadoResponse(
                        (EstadoPedido) row[0],
                        ((Number) row[1]).longValue()
                ))
                .toList();

        List<ProductoMasVendidoResponse> topProductos = pedidoDetalleRepository
                .obtenerProductosMasVendidos(EstadoPedido.CANCELADO, desde, hasta, PageRequest.of(0, limite))
                .stream()
                .map(row -> new ProductoMasVendidoResponse(
                        row[0] != null ? ((Number) row[0]).longValue() : null,
                        (String) row[1],
                        ((Number) row[2]).longValue(),
                        (BigDecimal) row[3]
                ))
                .toList();

        return new ReporteResumenResponse(
                desde,
                hasta,
                totalPedidos,
                pedidosValidos,
                importeTotalPedidosValidos,
                importePagosSimulados,
                NOTA_PAGOS_SIMULADOS,
                porEstado,
                topProductos
        );
    }

    @Transactional(readOnly = true)
    public String exportarResumenCsv(LocalDateTime desde, LocalDateTime hasta) {
        ReporteResumenResponse resumen = obtenerResumen(desde, hasta, 20);
        StringBuilder sb = new StringBuilder();
        sb.append("Seccion,Clave,Valor\n");
        sb.append("Resumen,Total pedidos,").append(resumen.totalPedidos()).append('\n');
        sb.append("Resumen,Pedidos no cancelados,").append(resumen.pedidosValidos()).append('\n');
        sb.append("Resumen,Importe total pedidos validos,").append(resumen.importeTotalPedidosValidos()).append('\n');
        sb.append("Resumen,Importe pagos simulados (PRUEBA),").append(resumen.importePagosSimuladosPagados()).append('\n');
        sb.append("Nota,Pagos simulados,\"").append(resumen.notaPagosSimulados()).append("\"\n");

        for (PedidosPorEstadoResponse item : resumen.pedidosPorEstado()) {
            sb.append("PedidosPorEstado,").append(item.estado()).append(',').append(item.cantidad()).append('\n');
        }
        for (ProductoMasVendidoResponse prod : resumen.productosMasVendidos()) {
            sb.append("ProductoMasVendido,\"")
                    .append(prod.nombreProducto().replace("\"", "\"\""))
                    .append("\",")
                    .append(prod.unidadesVendidas())
                    .append('\n');
        }
        return sb.toString();
    }
}
