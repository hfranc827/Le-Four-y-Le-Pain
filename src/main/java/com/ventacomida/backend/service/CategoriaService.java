package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.CategoriaRequest;
import com.ventacomida.backend.dto.response.CategoriaResponse;
import com.ventacomida.backend.entity.Categoria;
import com.ventacomida.backend.exception.ConflictException;
import com.ventacomida.backend.exception.ResourceNotFoundException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.CategoriaRepository;
import com.ventacomida.backend.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarActivas() {
        return categoriaRepository.findByActivaTrueOrderByNombreAsc()
                .stream()
                .map(dtoMapper::toCategoriaResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarTodas() {
        return categoriaRepository.findAllByOrderByNombreAsc()
                .stream()
                .map(dtoMapper::toCategoriaResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse obtenerPorId(Long id) {
        return dtoMapper.toCategoriaResponse(buscarPorId(id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe una categoría con ese nombre");
        }

        Categoria categoria = Categoria.builder()
                .nombre(nombre)
                .descripcion(request.descripcion() != null ? request.descripcion().trim() : null)
                .activa(request.activa() == null || request.activa())
                .build();

        return dtoMapper.toCategoriaResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarPorId(id);
        String nombre = request.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictException("Ya existe otra categoría con ese nombre");
        }

        categoria.setNombre(nombre);
        categoria.setDescripcion(request.descripcion() != null ? request.descripcion().trim() : null);
        if (request.activa() != null) {
            categoria.setActiva(request.activa());
        }

        return dtoMapper.toCategoriaResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse cambiarEstado(Long id, boolean activa) {
        Categoria categoria = buscarPorId(id);
        categoria.setActiva(activa);
        return dtoMapper.toCategoriaResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscarPorId(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new ConflictException("No se puede eliminar la categoría porque tiene productos asociados");
        }
        categoriaRepository.delete(categoria);
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));
    }
}
