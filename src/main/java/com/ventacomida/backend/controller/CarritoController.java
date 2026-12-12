package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.request.ActualizarCantidadCarritoRequest;
import com.ventacomida.backend.dto.request.CarritoItemRequest;
import com.ventacomida.backend.dto.response.CarritoResponse;
import com.ventacomida.backend.dto.response.PromocionEvaluacionResponse;
import com.ventacomida.backend.security.SecurityUtils;
import com.ventacomida.backend.service.CarritoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;

    @GetMapping
    public ResponseEntity<CarritoResponse> consultarCarrito(
            @RequestParam(required = false) String codigoPromocion
    ) {
        return ResponseEntity.ok(carritoService.consultarCarrito(SecurityUtils.getCurrentUserId(), codigoPromocion));
    }

    @PostMapping("/items")
    public ResponseEntity<CarritoResponse> agregarItem(@Valid @RequestBody CarritoItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(carritoService.agregarItem(SecurityUtils.getCurrentUserId(), request));
    }

    @PatchMapping("/items/{itemId}")
    public ResponseEntity<CarritoResponse> actualizarCantidad(
            @PathVariable Long itemId,
            @Valid @RequestBody ActualizarCantidadCarritoRequest request
    ) {
        return ResponseEntity.ok(
                carritoService.actualizarCantidad(SecurityUtils.getCurrentUserId(), itemId, request.cantidad())
        );
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CarritoResponse> eliminarItem(@PathVariable Long itemId) {
        return ResponseEntity.ok(carritoService.eliminarItem(SecurityUtils.getCurrentUserId(), itemId));
    }

    @DeleteMapping
    public ResponseEntity<Void> vaciarCarrito() {
        carritoService.vaciarCarrito(SecurityUtils.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/validar-promocion")
    public ResponseEntity<PromocionEvaluacionResponse> validarPromocion(@RequestParam String codigo) {
        return ResponseEntity.ok(carritoService.validarPromocionEnCarrito(SecurityUtils.getCurrentUserId(), codigo));
    }
}
