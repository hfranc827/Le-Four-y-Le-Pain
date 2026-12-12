package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.DireccionRequest;
import com.ventacomida.backend.dto.response.DireccionResponse;
import com.ventacomida.backend.entity.Direccion;
import com.ventacomida.backend.entity.Usuario;
import com.ventacomida.backend.exception.ResourceNotFoundException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.DireccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DireccionService {

    private final DireccionRepository direccionRepository;
    private final UsuarioService usuarioService;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public List<DireccionResponse> listarMisDirecciones(Long usuarioId) {
        return direccionRepository.findByUsuarioIdAndActivaTrueOrderByPrincipalDescIdDesc(usuarioId)
                .stream()
                .map(dtoMapper::toDireccionResponse)
                .toList();
    }

    @Transactional
    public DireccionResponse crearDireccion(Long usuarioId, DireccionRequest request) {
        Usuario usuario = usuarioService.buscarUsuarioPorId(usuarioId);
        if (request.principal()) {
            direccionRepository.limpiarPrincipalPorUsuario(usuarioId);
        }

        Direccion direccion = Direccion.builder()
                .usuario(usuario)
                .alias(request.alias() != null ? request.alias().trim() : null)
                .direccionCompleta(request.direccionCompleta().trim())
                .referencia(request.referencia() != null ? request.referencia().trim() : null)
                .principal(request.principal())
                .activa(true)
                .build();

        return dtoMapper.toDireccionResponse(direccionRepository.save(direccion));
    }

    @Transactional
    public DireccionResponse actualizarDireccion(Long usuarioId, Long direccionId, DireccionRequest request) {
        Direccion direccion = direccionRepository.findByIdAndUsuarioIdAndActivaTrue(direccionId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Dirección no encontrada"));

        if (request.principal()) {
            direccionRepository.limpiarPrincipalPorUsuario(usuarioId);
        }

        direccion.setAlias(request.alias() != null ? request.alias().trim() : null);
        direccion.setDireccionCompleta(request.direccionCompleta().trim());
        direccion.setReferencia(request.referencia() != null ? request.referencia().trim() : null);
        direccion.setPrincipal(request.principal());

        return dtoMapper.toDireccionResponse(direccionRepository.save(direccion));
    }

    @Transactional
    public void eliminarDireccion(Long usuarioId, Long direccionId) {
        Direccion direccion = direccionRepository.findByIdAndUsuarioIdAndActivaTrue(direccionId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Dirección no encontrada"));
        direccion.setActiva(false);
        direccion.setPrincipal(false);
        direccionRepository.save(direccion);
    }

    @Transactional(readOnly = true)
    public Direccion buscarDireccionActivaDeUsuario(Long usuarioId, Long direccionId) {
        return direccionRepository.findByIdAndUsuarioIdAndActivaTrue(direccionId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("La dirección seleccionada no pertenece al usuario o no existe"));
    }
}
