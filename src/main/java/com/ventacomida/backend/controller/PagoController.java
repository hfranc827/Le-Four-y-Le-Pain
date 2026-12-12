package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.request.ConfirmarPagoSimuladoRequest;
import com.ventacomida.backend.dto.request.IniciarPagoSimuladoRequest;
import com.ventacomida.backend.dto.response.PagoResponse;
import com.ventacomida.backend.security.SecurityUtils;
import com.ventacomida.backend.service.PagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @PostMapping("/simulado/iniciar")
    public ResponseEntity<PagoResponse> iniciarPagoSimulado(@Valid @RequestBody IniciarPagoSimuladoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pagoService.iniciarPagoSimulado(SecurityUtils.getCurrentUserId(), request));
    }

    @PostMapping("/simulado/{pagoId}/confirmar")
    public ResponseEntity<PagoResponse> confirmarPagoSimulado(
            @PathVariable Long pagoId,
            @Valid @RequestBody ConfirmarPagoSimuladoRequest request
    ) {
        return ResponseEntity.ok(
                pagoService.confirmarPagoSimulado(SecurityUtils.getCurrentUserId(), pagoId, request)
        );
    }
}
