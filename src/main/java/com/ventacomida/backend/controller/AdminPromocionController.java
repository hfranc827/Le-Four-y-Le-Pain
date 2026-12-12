package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.request.PromocionRequest;
import com.ventacomida.backend.dto.response.PromocionResponse;
import com.ventacomida.backend.service.PromocionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/promociones")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class AdminPromocionController {

    private final PromocionService promocionService;

    @GetMapping
    public ResponseEntity<List<PromocionResponse>> listarTodas() {
        return ResponseEntity.ok(promocionService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PromocionResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(promocionService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<PromocionResponse> crear(@Valid @RequestBody PromocionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(promocionService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PromocionResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PromocionRequest request
    ) {
        return ResponseEntity.ok(promocionService.actualizar(id, request));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<PromocionResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activa
    ) {
        return ResponseEntity.ok(promocionService.cambiarEstado(id, activa));
    }
}
