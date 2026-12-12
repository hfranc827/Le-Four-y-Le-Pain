package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.Pago;
import com.ventacomida.backend.enums.EstadoPago;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    boolean existsByPedidoIdAndEstado(Long pedidoId, EstadoPago estado);

    @EntityGraph(attributePaths = {"pedido", "pedido.usuario"})
    List<Pago> findByPedidoIdOrderByFechaPagoDesc(Long pedidoId);

    @EntityGraph(attributePaths = {"pedido", "pedido.usuario"})
    Page<Pago> findAllByOrderByFechaPagoDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"pedido", "pedido.usuario"})
    Page<Pago> findByEstadoOrderByFechaPagoDesc(EstadoPago estado, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(pg.monto), 0)
            FROM Pago pg
            WHERE pg.estado = :estadoPagado
              AND (:desde IS NULL OR pg.fechaPago >= :desde)
              AND (:hasta IS NULL OR pg.fechaPago <= :hasta)
            """)
    BigDecimal sumarMontoPorEstadoYFechas(@Param("estadoPagado") EstadoPago estadoPagado,
                                          @Param("desde") LocalDateTime desde,
                                          @Param("hasta") LocalDateTime hasta);
}
