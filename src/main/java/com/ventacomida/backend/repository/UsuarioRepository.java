package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.Usuario;
import com.ventacomida.backend.enums.RolUsuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Page<Usuario> findByRol(RolUsuario rol, Pageable pageable);

    @Query("""
            SELECT u FROM Usuario u
            WHERE u.rol = :rol
              AND (
                LOWER(u.nombres) LIKE LOWER(CONCAT('%', :termino, '%'))
                OR LOWER(u.apellidos) LIKE LOWER(CONCAT('%', :termino, '%'))
                OR LOWER(u.email) LIKE LOWER(CONCAT('%', :termino, '%'))
                OR LOWER(u.telefono) LIKE LOWER(CONCAT('%', :termino, '%'))
              )
            """)
    Page<Usuario> buscarPorRolYTermino(@Param("rol") RolUsuario rol,
                                       @Param("termino") String termino,
                                       Pageable pageable);
}
