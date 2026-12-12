package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.Carrito;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {

    @EntityGraph(attributePaths = {"items", "items.producto", "items.producto.categoria"})
    Optional<Carrito> findWithItemsByUsuarioId(Long usuarioId);

    Optional<Carrito> findByUsuarioId(Long usuarioId);
}
