package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.request.CrearPedidoRequest;
import com.ventacomida.backend.dto.response.PagoResponse;
import com.ventacomida.backend.dto.response.PedidoDetalleCompletoResponse;
import com.ventacomida.backend.dto.response.PedidoResumenResponse;
import com.ventacomida.backend.security.SecurityUtils;
import com.ventacomida.backend.service.PagoService;
import com.ventacomida.backend.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;
    private final PagoService pagoService;

    @PostMapping
    public ResponseEntity<PedidoDetalleCompletoResponse> crearPedido(@Valid @RequestBody CrearPedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.crearDesdeCarrito(SecurityUtils.getCurrentUserId(), request));
    }

    @GetMapping
    public ResponseEntity<List<PedidoResumenResponse>> listarMisPedidos() {
        return ResponseEntity.ok(pedidoService.listarMisPedidos(SecurityUtils.getCurrentUserId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoDetalleCompletoResponse> obtenerMiPedido(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtenerMiPedido(SecurityUtils.getCurrentUserId(), id));
    }

    @GetMapping("/{id}/pagos")
    public ResponseEntity<List<PagoResponse>> listarPagosDeMiPedido(@PathVariable Long id) {
        return ResponseEntity.ok(pagoService.listarPagosDeMiPedido(SecurityUtils.getCurrentUserId(), id));
    }
}
