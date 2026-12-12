package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.PedidoDetalle;
import com.ventacomida.backend.enums.EstadoPedido;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalle, Long> {

    boolean existsByProductoId(Long productoId);

    @Query("""
            SELECT d.producto.id, d.nombreProducto, SUM(d.cantidad), SUM(d.subtotal)
            FROM PedidoDetalle d
            WHERE d.pedido.estado <> :estadoCancelado
              AND (:desde IS NULL OR d.pedido.fechaCreacion >= :desde)
              AND (:hasta IS NULL OR d.pedido.fechaCreacion <= :hasta)
            GROUP BY d.producto.id, d.nombreProducto
            ORDER BY SUM(d.cantidad) DESC
            """)
    List<Object[]> obtenerProductosMasVendidos(@Param("estadoCancelado") EstadoPedido estadoCancelado,
                                               @Param("desde") LocalDateTime desde,
                                               @Param("hasta") LocalDateTime hasta,
                                               Pageable pageable);
}
