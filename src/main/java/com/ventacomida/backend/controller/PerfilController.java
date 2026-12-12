package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.request.ActualizarPerfilRequest;
import com.ventacomida.backend.dto.request.CambiarPasswordRequest;
import com.ventacomida.backend.dto.request.DireccionRequest;
import com.ventacomida.backend.dto.response.DireccionResponse;
import com.ventacomida.backend.dto.response.UsuarioResponse;
import com.ventacomida.backend.security.SecurityUtils;
import com.ventacomida.backend.service.DireccionService;
import com.ventacomida.backend.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/perfil")
@RequiredArgsConstructor
public class PerfilController {

    private final UsuarioService usuarioService;
    private final DireccionService direccionService;

    @GetMapping
    public ResponseEntity<UsuarioResponse> obtenerPerfil() {
        return ResponseEntity.ok(usuarioService.obtenerPerfil(SecurityUtils.getCurrentUserId()));
    }

    @PutMapping
    public ResponseEntity<UsuarioResponse> actualizarPerfil(@Valid @RequestBody ActualizarPerfilRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarPerfil(SecurityUtils.getCurrentUserId(), request));
    }

    @PatchMapping("/password")
    public ResponseEntity<Void> cambiarPassword(@Valid @RequestBody CambiarPasswordRequest request) {
        usuarioService.cambiarPassword(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/direcciones")
    public ResponseEntity<List<DireccionResponse>> listarDirecciones() {
        return ResponseEntity.ok(direccionService.listarMisDirecciones(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/direcciones")
    public ResponseEntity<DireccionResponse> crearDireccion(@Valid @RequestBody DireccionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(direccionService.crearDireccion(SecurityUtils.getCurrentUserId(), request));
    }

    @PutMapping("/direcciones/{id}")
    public ResponseEntity<DireccionResponse> actualizarDireccion(
            @PathVariable Long id,
            @Valid @RequestBody DireccionRequest request
    ) {
        return ResponseEntity.ok(direccionService.actualizarDireccion(SecurityUtils.getCurrentUserId(), id, request));
    }

    @DeleteMapping("/direcciones/{id}")
    public ResponseEntity<Void> eliminarDireccion(@PathVariable Long id) {
        direccionService.eliminarDireccion(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
