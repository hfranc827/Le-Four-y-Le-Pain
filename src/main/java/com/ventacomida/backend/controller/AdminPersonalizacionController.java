package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.request.GrupoPersonalizacionRequest;
import com.ventacomida.backend.dto.request.OpcionPersonalizacionRequest;
import com.ventacomida.backend.dto.response.GrupoPersonalizacionResponse;
import com.ventacomida.backend.dto.response.OpcionPersonalizacionResponse;
import com.ventacomida.backend.service.PersonalizacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/personalizaciones")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class AdminPersonalizacionController {

    private final PersonalizacionService personalizacionService;

    @GetMapping("/grupos")
    public ResponseEntity<List<GrupoPersonalizacionResponse>> listarGrupos(
            @RequestParam(defaultValue = "false") boolean soloActivos
    ) {
        return ResponseEntity.ok(personalizacionService.listarGrupos(soloActivos));
    }

    @GetMapping("/grupos/{id}")
    public ResponseEntity<GrupoPersonalizacionResponse> obtenerGrupo(@PathVariable Long id) {
        return ResponseEntity.ok(personalizacionService.obtenerGrupo(id));
    }

    @PostMapping("/grupos")
    public ResponseEntity<GrupoPersonalizacionResponse> crearGrupo(
            @Valid @RequestBody GrupoPersonalizacionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personalizacionService.crearGrupo(request));
    }

    @PutMapping("/grupos/{id}")
    public ResponseEntity<GrupoPersonalizacionResponse> actualizarGrupo(
            @PathVariable Long id,
            @Valid @RequestBody GrupoPersonalizacionRequest request
    ) {
        return ResponseEntity.ok(personalizacionService.actualizarGrupo(id, request));
    }

    @PatchMapping("/grupos/{id}/estado")
    public ResponseEntity<GrupoPersonalizacionResponse> cambiarEstadoGrupo(
            @PathVariable Long id,
            @RequestParam boolean activo
    ) {
        return ResponseEntity.ok(personalizacionService.cambiarEstadoGrupo(id, activo));
    }

    @PostMapping("/grupos/{grupoId}/opciones")
    public ResponseEntity<OpcionPersonalizacionResponse> agregarOpcion(
            @PathVariable Long grupoId,
            @Valid @RequestBody OpcionPersonalizacionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(personalizacionService.agregarOpcion(grupoId, request));
    }

    @PutMapping("/opciones/{opcionId}")
    public ResponseEntity<OpcionPersonalizacionResponse> actualizarOpcion(
            @PathVariable Long opcionId,
            @Valid @RequestBody OpcionPersonalizacionRequest request
    ) {
        return ResponseEntity.ok(personalizacionService.actualizarOpcion(opcionId, request));
    }

    @PatchMapping("/opciones/{opcionId}/estado")
    public ResponseEntity<OpcionPersonalizacionResponse> cambiarEstadoOpcion(
            @PathVariable Long opcionId,
            @RequestParam boolean activo
    ) {
        return ResponseEntity.ok(personalizacionService.cambiarEstadoOpcion(opcionId, activo));
    }
}
