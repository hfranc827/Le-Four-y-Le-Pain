package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.ProductoRequest;
import com.ventacomida.backend.dto.response.ProductoDetalleResponse;
import com.ventacomida.backend.dto.response.ProductoResumenResponse;
import com.ventacomida.backend.entity.Categoria;
import com.ventacomida.backend.entity.GrupoPersonalizacion;
import com.ventacomida.backend.entity.Producto;
import com.ventacomida.backend.exception.ConflictException;
import com.ventacomida.backend.exception.ResourceNotFoundException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.PedidoDetalleRepository;
import com.ventacomida.backend.repository.ProductoRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final CategoriaService categoriaService;
    private final PersonalizacionService personalizacionService;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public Page<ProductoResumenResponse> buscarCatalogo(
            String nombre,
            Long categoriaId,
            BigDecimal precioMin,
            BigDecimal precioMax,
            Boolean destacado,
            Pageable pageable
    ) {
        Specification<Producto> spec = crearEspecificacion(nombre, categoriaId, precioMin, precioMax, destacado, true, null, true);
        return productoRepository.findAll(spec, pageable).map(dtoMapper::toProductoResumen);
    }

    @Transactional(readOnly = true)
    public List<ProductoResumenResponse> listarDestacados() {
        return productoRepository.findByActivoTrueAndDestacadoTrueOrderByNombreAsc().stream()
                .filter(p -> p.getCategoria().isActiva())
                .map(dtoMapper::toProductoResumen)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoDetalleResponse obtenerDetallePublico(Long id) {
        Producto producto = productoRepository.findWithDetallesById(id)
                .filter(p -> p.isActivo() && p.getCategoria().isActiva())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
        return dtoMapper.toProductoDetalle(producto, true);
    }

    @Transactional(readOnly = true)
    public Page<ProductoResumenResponse> listarAdmin(
            String nombre,
            Long categoriaId,
            Boolean activo,
            Boolean disponible,
            Pageable pageable
    ) {
        Specification<Producto> spec = crearEspecificacion(nombre, categoriaId, null, null, null, activo, disponible, false);
        return productoRepository.findAll(spec, pageable).map(dtoMapper::toProductoResumen);
    }

    @Transactional(readOnly = true)
    public ProductoDetalleResponse obtenerDetalleAdmin(Long id) {
        return dtoMapper.toProductoDetalle(buscarConDetallesPorId(id), false);
    }

    @Transactional
    public ProductoDetalleResponse crear(ProductoRequest request) {
        Categoria categoria = categoriaService.buscarPorId(request.categoriaId());
        Set<GrupoPersonalizacion> grupos = personalizacionService.resolverGrupos(request.grupoPersonalizacionIds());

        Producto producto = Producto.builder()
                .categoria(categoria)
                .nombre(request.nombre().trim())
                .descripcion(request.descripcion() != null ? request.descripcion().trim() : null)
                .precio(request.precio())
                .imagenUrl(request.imagenUrl() != null ? request.imagenUrl().trim() : null)
                .disponible(request.disponible() == null || request.disponible())
                .activo(request.activo() == null || request.activo())
                .destacado(Boolean.TRUE.equals(request.destacado()))
                .gruposPersonalizacion(grupos)
                .build();

        Producto guardado = productoRepository.save(producto);
        return dtoMapper.toProductoDetalle(buscarConDetallesPorId(guardado.getId()), false);
    }

    @Transactional
    public ProductoDetalleResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarConDetallesPorId(id);
        Categoria categoria = categoriaService.buscarPorId(request.categoriaId());

        producto.setCategoria(categoria);
        producto.setNombre(request.nombre().trim());
        producto.setDescripcion(request.descripcion() != null ? request.descripcion().trim() : null);
        producto.setPrecio(request.precio());
        producto.setImagenUrl(request.imagenUrl() != null ? request.imagenUrl().trim() : null);
        if (request.disponible() != null) {
            producto.setDisponible(request.disponible());
        }
        if (request.activo() != null) {
            producto.setActivo(request.activo());
        }
        if (request.destacado() != null) {
            producto.setDestacado(request.destacado());
        }
        if (request.grupoPersonalizacionIds() != null) {
            producto.setGruposPersonalizacion(personalizacionService.resolverGrupos(request.grupoPersonalizacionIds()));
        }

        productoRepository.save(producto);
        return dtoMapper.toProductoDetalle(buscarConDetallesPorId(id), false);
    }

    @Transactional
    public ProductoDetalleResponse cambiarActivo(Long id, boolean activo) {
        Producto producto = buscarConDetallesPorId(id);
        producto.setActivo(activo);
        productoRepository.save(producto);
        return dtoMapper.toProductoDetalle(producto, false);
    }

    @Transactional
    public ProductoDetalleResponse cambiarDisponibilidad(Long id, boolean disponible) {
        Producto producto = buscarConDetallesPorId(id);
        producto.setDisponible(disponible);
        productoRepository.save(producto);
        return dtoMapper.toProductoDetalle(producto, false);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarConDetallesPorId(id);
        if (pedidoDetalleRepository.existsByProductoId(id)) {
            throw new ConflictException("No se puede eliminar el producto porque tiene historial de pedidos; desactívelo en su lugar");
        }
        productoRepository.delete(producto);
    }

    public Producto buscarConDetallesPorId(Long id) {
        return productoRepository.findWithDetallesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
    }

    private Specification<Producto> crearEspecificacion(
            String nombre,
            Long categoriaId,
            BigDecimal precioMin,
            BigDecimal precioMax,
            Boolean destacado,
            Boolean activo,
            Boolean disponible,
            boolean soloCategoriaActiva
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (nombre != null && !nombre.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("nombre")), "%" + nombre.trim().toLowerCase() + "%"));
            }
            if (categoriaId != null) {
                predicates.add(cb.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (soloCategoriaActiva) {
                predicates.add(cb.isTrue(root.get("categoria").get("activa")));
            }
            if (precioMin != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("precio"), precioMin));
            }
            if (precioMax != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("precio"), precioMax));
            }
            if (destacado != null) {
                predicates.add(cb.equal(root.get("destacado"), destacado));
            }
            if (activo != null) {
                predicates.add(cb.equal(root.get("activo"), activo));
            }
            if (disponible != null) {
                predicates.add(cb.equal(root.get("disponible"), disponible));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
