package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.Promocion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PromocionRepository extends JpaRepository<Promocion, Long> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    @EntityGraph(attributePaths = {"productosAplicables", "categoriasAplicables"})
    Optional<Promocion> findByCodigoIgnoreCase(String codigo);

    @EntityGraph(attributePaths = {"productosAplicables", "categoriasAplicables"})
    Optional<Promocion> findWithAlcanceById(Long id);

    @EntityGraph(attributePaths = {"productosAplicables", "categoriasAplicables"})
    @Query("""
            SELECT p FROM Promocion p
            WHERE p.activa = true
              AND p.fechaInicio <= :ahora
              AND p.fechaFin >= :ahora
            ORDER BY p.fechaFin ASC
            """)
    List<Promocion> findVigentes(@Param("ahora") LocalDateTime ahora);
}
