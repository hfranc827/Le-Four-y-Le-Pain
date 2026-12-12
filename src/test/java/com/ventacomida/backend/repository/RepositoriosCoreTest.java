package com.ventacomida.backend.repository;

import com.ventacomida.backend.entity.Categoria;
import com.ventacomida.backend.entity.Producto;
import com.ventacomida.backend.entity.Usuario;
import com.ventacomida.backend.enums.RolUsuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class RepositoriosCoreTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Test
    void guardaYBuscaUsuarioPorCorreoYTermino() {
        Usuario usuario = Usuario.builder()
                .nombres("Lucia")
                .apellidos("Ramirez")
                .email("lucia@test.com")
                .password("$2a$10$hashDePrueba")
                .telefono("987654321")
                .rol(RolUsuario.USUARIO)
                .activo(true)
                .build();
        usuarioRepository.save(usuario);

        assertTrue(usuarioRepository.existsByEmailIgnoreCase("LUCIA@test.com"));
        var pagina = usuarioRepository.buscarPorRolYTermino(RolUsuario.USUARIO, "lucia", PageRequest.of(0, 10));
        assertEquals(1, pagina.getTotalElements());
    }

    @Test
    void guardaCategoriaYProductoRelacionados() {
        Categoria pizzas = categoriaRepository.save(
                Categoria.builder().nombre("Pizzas Artesanales").descripcion("Horno de piedra").activa(true).build()
        );

        Producto pepperoni = productoRepository.save(
                Producto.builder()
                        .categoria(pizzas)
                        .nombre("Pizza Pepperoni")
                        .descripcion("Clásica")
                        .precio(new BigDecimal("35.00"))
                        .disponible(true)
                        .activo(true)
                        .destacado(true)
                        .build()
        );

        assertNotNull(pepperoni.getId());
        assertTrue(productoRepository.existsByCategoriaId(pizzas.getId()));
        assertEquals(1, productoRepository.findByActivoTrueAndDestacadoTrueOrderByNombreAsc().size());
    }
}
