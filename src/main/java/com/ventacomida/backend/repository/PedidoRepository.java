package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.Pedido;
import com.ventacomida.backend.enums.EstadoPedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long>, JpaSpecificationExecutor<Pedido> {

    boolean existsByCodigoPedido(String codigoPedido);

    @EntityGraph(attributePaths = {"usuario"})
    Optional<Pedido> findWithDetallesById(Long id);

    @EntityGraph(attributePaths = {"usuario"})
    Optional<Pedido> findWithDetallesByCodigoPedido(String codigoPedido);

    @EntityGraph(attributePaths = {"detalles"})
    List<Pedido> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);

    @Query("""
            SELECT p.estado, COUNT(p)
            FROM Pedido p
            WHERE (:desde IS NULL OR p.fechaCreacion >= :desde)
              AND (:hasta IS NULL OR p.fechaCreacion <= :hasta)
            GROUP BY p.estado
            """)
    List<Object[]> contarPorEstado(@Param("desde") LocalDateTime desde,
                                   @Param("hasta") LocalDateTime hasta);

    @Query("""
            SELECT COUNT(p), COALESCE(SUM(p.total), 0)
            FROM Pedido p
            WHERE p.estado <> :estadoCancelado
              AND (:desde IS NULL OR p.fechaCreacion >= :desde)
              AND (:hasta IS NULL OR p.fechaCreacion <= :hasta)
            """)
    List<Object[]> obtenerResumenPedidosValidos(@Param("estadoCancelado") EstadoPedido estadoCancelado,
                                                @Param("desde") LocalDateTime desde,
                                                @Param("hasta") LocalDateTime hasta);

    @Query("""
            SELECT COUNT(p)
            FROM Pedido p
            WHERE (:desde IS NULL OR p.fechaCreacion >= :desde)
              AND (:hasta IS NULL OR p.fechaCreacion <= :hasta)
            """)
    long contarTodosEnRango(@Param("desde") LocalDateTime desde,
                            @Param("hasta") LocalDateTime hasta);
}
