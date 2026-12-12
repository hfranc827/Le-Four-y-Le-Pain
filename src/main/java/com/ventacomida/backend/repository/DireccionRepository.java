package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.Direccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DireccionRepository extends JpaRepository<Direccion, Long> {

    List<Direccion> findByUsuarioIdAndActivaTrueOrderByPrincipalDescIdDesc(Long usuarioId);

    Optional<Direccion> findByIdAndUsuarioIdAndActivaTrue(Long id, Long usuarioId);

    @Modifying
    @Query("UPDATE Direccion d SET d.principal = false WHERE d.usuario.id = :usuarioId AND d.principal = true")
    void limpiarPrincipalPorUsuario(@Param("usuarioId") Long usuarioId);
}
