package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.request.ProductoRequest;
import com.ventacomida.backend.dto.response.ProductoDetalleResponse;
import com.ventacomida.backend.dto.response.ProductoResumenResponse;
import com.ventacomida.backend.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/productos")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class AdminProductoController {

    private final ProductoService productoService;

    @GetMapping
    public ResponseEntity<Page<ProductoResumenResponse>> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Boolean activo,
            @RequestParam(required = false) Boolean disponible,
            @PageableDefault(size = 20, sort = "nombre") Pageable pageable
    ) {
        return ResponseEntity.ok(productoService.listarAdmin(nombre, categoriaId, activo, disponible, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoDetalleResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerDetalleAdmin(id));
    }

    @PostMapping
    public ResponseEntity<ProductoDetalleResponse> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoDetalleResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request
    ) {
        return ResponseEntity.ok(productoService.actualizar(id, request));
    }

    @PatchMapping("/{id}/activo")
    public ResponseEntity<ProductoDetalleResponse> cambiarActivo(
            @PathVariable Long id,
            @RequestParam boolean activo
    ) {
        return ResponseEntity.ok(productoService.cambiarActivo(id, activo));
    }

    @PatchMapping("/{id}/disponibilidad")
    public ResponseEntity<ProductoDetalleResponse> cambiarDisponibilidad(
            @PathVariable Long id,
            @RequestParam boolean disponible
    ) {
        return ResponseEntity.ok(productoService.cambiarDisponibilidad(id, disponible));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
