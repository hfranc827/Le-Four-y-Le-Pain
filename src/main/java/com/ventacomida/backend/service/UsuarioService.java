package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.ActualizarPerfilRequest;
import com.ventacomida.backend.dto.request.CambiarPasswordRequest;
import com.ventacomida.backend.dto.response.UsuarioResponse;
import com.ventacomida.backend.entity.Usuario;
import com.ventacomida.backend.enums.RolUsuario;
import com.ventacomida.backend.exception.BadRequestException;
import com.ventacomida.backend.exception.ResourceNotFoundException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfil(Long usuarioId) {
        return dtoMapper.toUsuarioResponse(buscarUsuarioPorId(usuarioId));
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(Long usuarioId, ActualizarPerfilRequest request) {
        Usuario usuario = buscarUsuarioPorId(usuarioId);
        usuario.setNombres(request.nombres().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setTelefono(request.telefono().trim());
        return dtoMapper.toUsuarioResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void cambiarPassword(Long usuarioId, CambiarPasswordRequest request) {
        Usuario usuario = buscarUsuarioPorId(usuarioId);
        if (!passwordEncoder.matches(request.passwordActual(), usuario.getPassword())) {
            throw new BadRequestException("La contraseña actual es incorrecta");
        }
        if (passwordEncoder.matches(request.passwordNueva(), usuario.getPassword())) {
            throw new BadRequestException("La nueva contraseña debe ser diferente a la actual");
        }
        usuario.setPassword(passwordEncoder.encode(request.passwordNueva()));
        usuario.setTokenVersion(usuario.getTokenVersion() + 1);
        usuarioRepository.save(usuario);
        log.info("Contraseña actualizada para usuario id={}", usuarioId);
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listarClientes(String termino, Pageable pageable) {
        Page<Usuario> clientes = (termino != null && !termino.isBlank())
                ? usuarioRepository.buscarPorRolYTermino(RolUsuario.USUARIO, termino.trim(), pageable)
                : usuarioRepository.findByRol(RolUsuario.USUARIO, pageable);
        return clientes.map(dtoMapper::toUsuarioResponse);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerClientePorId(Long clienteId) {
        Usuario cliente = buscarClientePorId(clienteId);
        return dtoMapper.toUsuarioResponse(cliente);
    }

    @Transactional
    public UsuarioResponse cambiarEstadoCliente(Long clienteId, boolean activo) {
        Usuario cliente = buscarClientePorId(clienteId);
        cliente.setActivo(activo);
        if (!activo) {
            cliente.setTokenVersion(cliente.getTokenVersion() + 1);
        }
        Usuario guardado = usuarioRepository.save(cliente);
        log.info("Estado de cliente id={} actualizado a activo={}", clienteId, activo);
        return dtoMapper.toUsuarioResponse(guardado);
    }

    public Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private Usuario buscarClientePorId(Long clienteId) {
        Usuario usuario = buscarUsuarioPorId(clienteId);
        if (usuario.getRol() != RolUsuario.USUARIO) {
            throw new ResourceNotFoundException("Cliente no encontrado");
        }
        return usuario;
    }
}
