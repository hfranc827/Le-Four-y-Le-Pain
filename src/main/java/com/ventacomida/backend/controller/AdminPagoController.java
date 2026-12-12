package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.response.PagoResponse;
import com.ventacomida.backend.enums.EstadoPago;
import com.ventacomida.backend.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/pagos")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class AdminPagoController {

    private final PagoService pagoService;

    @GetMapping
    public ResponseEntity<Page<PagoResponse>> listarPagos(
            @RequestParam(required = false) EstadoPago estado,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(pagoService.listarPagosAdmin(estado, pageable));
    }

    @GetMapping("/pedido/{pedidoId}")
    public ResponseEntity<List<PagoResponse>> listarPagosPorPedido(@PathVariable Long pedidoId) {
        return ResponseEntity.ok(pagoService.listarPagosPorPedidoAdmin(pedidoId));
    }
}
