package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.Producto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long>, JpaSpecificationExecutor<Producto> {

    boolean existsByCategoriaId(Long categoriaId);

    @EntityGraph(attributePaths = {"categoria", "gruposPersonalizacion"})
    Optional<Producto> findWithDetallesById(Long id);

    @EntityGraph(attributePaths = {"categoria"})
    List<Producto> findByActivoTrueAndDestacadoTrueOrderByNombreAsc();
}
