package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.ConfiguracionNegocio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConfiguracionNegocioRepository extends JpaRepository<ConfiguracionNegocio, Long> {

    Optional<ConfiguracionNegocio> findTopByOrderByIdAsc();
}
