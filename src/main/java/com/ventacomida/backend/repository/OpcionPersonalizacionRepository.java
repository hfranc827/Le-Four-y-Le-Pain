package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.OpcionPersonalizacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface OpcionPersonalizacionRepository extends JpaRepository<OpcionPersonalizacion, Long> {

    List<OpcionPersonalizacion> findByGrupoIdOrderByNombreAsc(Long grupoId);

    @EntityGraph(attributePaths = "grupo")
    List<OpcionPersonalizacion> findByIdIn(Collection<Long> ids);
}
