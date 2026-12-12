package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.request.ConfiguracionNegocioRequest;
import com.ventacomida.backend.dto.response.ConfiguracionNegocioResponse;
import com.ventacomida.backend.service.ConfiguracionNegocioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/negocio")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class AdminNegocioController {

    private final ConfiguracionNegocioService configuracionNegocioService;

    @GetMapping
    public ResponseEntity<ConfiguracionNegocioResponse> obtener() {
        return ResponseEntity.ok(configuracionNegocioService.obtener());
    }

    @PutMapping
    public ResponseEntity<ConfiguracionNegocioResponse> actualizar(
            @Valid @RequestBody ConfiguracionNegocioRequest request
    ) {
        return ResponseEntity.ok(configuracionNegocioService.actualizar(request));
    }
}
