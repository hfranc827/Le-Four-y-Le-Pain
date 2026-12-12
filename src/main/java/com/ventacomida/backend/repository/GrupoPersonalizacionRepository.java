package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.GrupoPersonalizacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GrupoPersonalizacionRepository extends JpaRepository<GrupoPersonalizacion, Long> {

    @EntityGraph(attributePaths = "opciones")
    List<GrupoPersonalizacion> findAllByOrderByNombreAsc();

    @EntityGraph(attributePaths = "opciones")
    List<GrupoPersonalizacion> findByActivoTrueOrderByNombreAsc();

    @EntityGraph(attributePaths = "opciones")
    Optional<GrupoPersonalizacion> findWithOpcionesById(Long id);
}
