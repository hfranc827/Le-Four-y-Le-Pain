package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.request.LoginRequest;
import com.ventacomida.backend.dto.request.RegistroRequest;
import com.ventacomida.backend.dto.response.AuthResponse;
import com.ventacomida.backend.security.SecurityUtils;
import com.ventacomida.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        authService.cerrarSesion(SecurityUtils.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}
