package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.GrupoPersonalizacionRequest;
import com.ventacomida.backend.dto.request.OpcionPersonalizacionRequest;
import com.ventacomida.backend.dto.response.GrupoPersonalizacionResponse;
import com.ventacomida.backend.dto.response.OpcionPersonalizacionResponse;
import com.ventacomida.backend.entity.GrupoPersonalizacion;
import com.ventacomida.backend.entity.OpcionPersonalizacion;
import com.ventacomida.backend.entity.Producto;
import com.ventacomida.backend.enums.TipoSeleccion;
import com.ventacomida.backend.exception.BadRequestException;
import com.ventacomida.backend.exception.ResourceNotFoundException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.GrupoPersonalizacionRepository;
import com.ventacomida.backend.repository.OpcionPersonalizacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonalizacionService {

    private final GrupoPersonalizacionRepository grupoRepository;
    private final OpcionPersonalizacionRepository opcionRepository;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public List<GrupoPersonalizacionResponse> listarGrupos(boolean soloActivos) {
        List<GrupoPersonalizacion> grupos = soloActivos
                ? grupoRepository.findByActivoTrueOrderByNombreAsc()
                : grupoRepository.findAllByOrderByNombreAsc();
        return grupos.stream()
                .map(g -> dtoMapper.toGrupoResponse(g, soloActivos))
                .toList();
    }

    @Transactional(readOnly = true)
    public GrupoPersonalizacionResponse obtenerGrupo(Long id) {
        GrupoPersonalizacion grupo = buscarGrupoPorId(id);
        return dtoMapper.toGrupoResponse(grupo, false);
    }

    @Transactional
    public GrupoPersonalizacionResponse crearGrupo(GrupoPersonalizacionRequest request) {
        GrupoPersonalizacion grupo = GrupoPersonalizacion.builder()
                .nombre(request.nombre().trim())
                .descripcion(request.descripcion() != null ? request.descripcion().trim() : null)
                .tipoSeleccion(request.tipoSeleccion())
                .obligatorio(request.obligatorio())
                .activo(request.activo() == null || request.activo())
                .build();
        return dtoMapper.toGrupoResponse(grupoRepository.save(grupo), false);
    }

    @Transactional
    public GrupoPersonalizacionResponse actualizarGrupo(Long id, GrupoPersonalizacionRequest request) {
        GrupoPersonalizacion grupo = buscarGrupoPorId(id);
        grupo.setNombre(request.nombre().trim());
        grupo.setDescripcion(request.descripcion() != null ? request.descripcion().trim() : null);
        grupo.setTipoSeleccion(request.tipoSeleccion());
        grupo.setObligatorio(request.obligatorio());
        if (request.activo() != null) {
            grupo.setActivo(request.activo());
        }
        return dtoMapper.toGrupoResponse(grupoRepository.save(grupo), false);
    }

    @Transactional
    public GrupoPersonalizacionResponse cambiarEstadoGrupo(Long id, boolean activo) {
        GrupoPersonalizacion grupo = buscarGrupoPorId(id);
        grupo.setActivo(activo);
        return dtoMapper.toGrupoResponse(grupoRepository.save(grupo), false);
    }

    @Transactional
    public OpcionPersonalizacionResponse agregarOpcion(Long grupoId, OpcionPersonalizacionRequest request) {
        GrupoPersonalizacion grupo = buscarGrupoPorId(grupoId);
        OpcionPersonalizacion opcion = OpcionPersonalizacion.builder()
                .grupo(grupo)
                .nombre(request.nombre().trim())
                .precioAdicional(request.precioAdicional())
                .activo(request.activo() == null || request.activo())
                .build();
        return dtoMapper.toOpcionResponse(opcionRepository.save(opcion));
    }

    @Transactional
    public OpcionPersonalizacionResponse actualizarOpcion(Long opcionId, OpcionPersonalizacionRequest request) {
        OpcionPersonalizacion opcion = opcionRepository.findById(opcionId)
                .orElseThrow(() -> new ResourceNotFoundException("Opción de personalización no encontrada"));
        opcion.setNombre(request.nombre().trim());
        opcion.setPrecioAdicional(request.precioAdicional());
        if (request.activo() != null) {
            opcion.setActivo(request.activo());
        }
        return dtoMapper.toOpcionResponse(opcionRepository.save(opcion));
    }

    @Transactional
    public OpcionPersonalizacionResponse cambiarEstadoOpcion(Long opcionId, boolean activo) {
        OpcionPersonalizacion opcion = opcionRepository.findById(opcionId)
                .orElseThrow(() -> new ResourceNotFoundException("Opción de personalización no encontrada"));
        opcion.setActivo(activo);
        return dtoMapper.toOpcionResponse(opcionRepository.save(opcion));
    }

    public Set<GrupoPersonalizacion> resolverGrupos(Set<Long> grupoIds) {
        if (grupoIds == null || grupoIds.isEmpty()) {
            return new LinkedHashSet<>();
        }
        List<GrupoPersonalizacion> grupos = grupoRepository.findAllById(grupoIds);
        if (grupos.size() != grupoIds.size()) {
            throw new BadRequestException("Uno o más grupos de personalización no existen");
        }
        return new LinkedHashSet<>(grupos);
    }

    public Set<OpcionPersonalizacion> validarOpcionesParaProducto(Producto producto, Set<Long> opcionIds) {
        Set<GrupoPersonalizacion> gruposHabilitados = producto.getGruposPersonalizacion().stream()
                .filter(GrupoPersonalizacion::isActivo)
                .collect(Collectors.toSet());

        Set<Long> idsHabilitadosGrupos = gruposHabilitados.stream()
                .map(GrupoPersonalizacion::getId)
                .collect(Collectors.toSet());

        Set<OpcionPersonalizacion> seleccionadas = new LinkedHashSet<>();
        if (opcionIds != null && !opcionIds.isEmpty()) {
            List<OpcionPersonalizacion> encontradas = opcionRepository.findByIdIn(opcionIds);
            if (encontradas.size() != opcionIds.size()) {
                throw new BadRequestException("Una o más opciones de personalización no existen");
            }
            for (OpcionPersonalizacion opcion : encontradas) {
                GrupoPersonalizacion grupo = opcion.getGrupo();
                if (!opcion.isActivo() || !grupo.isActivo()) {
                    throw new BadRequestException("La opción '" + opcion.getNombre() + "' no está disponible");
                }
                if (!idsHabilitadosGrupos.contains(grupo.getId())) {
                    throw new BadRequestException("La opción '" + opcion.getNombre() + "' no está habilitada para este producto");
                }
                seleccionadas.add(opcion);
            }
        }

        Map<Long, List<OpcionPersonalizacion>> porGrupo = seleccionadas.stream()
                .collect(Collectors.groupingBy(o -> o.getGrupo().getId()));

        for (GrupoPersonalizacion grupo : gruposHabilitados) {
            List<OpcionPersonalizacion> elegidas = porGrupo.getOrDefault(grupo.getId(), List.of());
            if (grupo.isObligatorio() && elegidas.isEmpty()) {
                boolean tieneOpcionesActivas = grupo.getOpciones().stream().anyMatch(OpcionPersonalizacion::isActivo);
                if (tieneOpcionesActivas) {
                    throw new BadRequestException("Debe seleccionar una opción en '" + grupo.getNombre() + "'");
                }
            }
            if (grupo.getTipoSeleccion() == TipoSeleccion.UNICA && elegidas.size() > 1) {
                throw new BadRequestException("Solo puede seleccionar una opción en '" + grupo.getNombre() + "'");
            }
        }

        return seleccionadas;
    }

    private GrupoPersonalizacion buscarGrupoPorId(Long id) {
        return grupoRepository.findWithOpcionesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo de personalización no encontrado"));
    }
}
