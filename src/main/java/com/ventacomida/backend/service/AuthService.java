package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.LoginRequest;
import com.ventacomida.backend.dto.request.RegistroRequest;
import com.ventacomida.backend.dto.response.AuthResponse;
import com.ventacomida.backend.entity.Usuario;
import com.ventacomida.backend.enums.RolUsuario;
import com.ventacomida.backend.exception.ConflictException;
import com.ventacomida.backend.exception.ResourceNotFoundException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.UsuarioRepository;
import com.ventacomida.backend.security.CustomUserDetails;
import com.ventacomida.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final DtoMapper dtoMapper;

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ConflictException("El correo electrónico ya se encuentra registrado");
        }

        Usuario usuario = Usuario.builder()
                .nombres(request.nombres().trim())
                .apellidos(request.apellidos().trim())
                .email(emailNormalizado)
                .password(passwordEncoder.encode(request.password()))
                .telefono(request.telefono().trim())
                .rol(RolUsuario.USUARIO)
                .activo(true)
                .tokenVersion(0)
                .build();

        Usuario guardado = usuarioRepository.save(usuario);
        CustomUserDetails userDetails = new CustomUserDetails(guardado);
        String token = jwtService.generateToken(userDetails);
        log.info("Nuevo usuario registrado con id={} y rol={}", guardado.getId(), guardado.getRol());
        return new AuthResponse(token, dtoMapper.toUsuarioResponse(guardado));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email().trim().toLowerCase(),
                        request.password()
                )
        );
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Usuario usuario = usuarioRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token, dtoMapper.toUsuarioResponse(usuario));
    }

    @Transactional
    public void cerrarSesion(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        usuario.setTokenVersion(usuario.getTokenVersion() + 1);
        usuarioRepository.save(usuario);
    }
}
