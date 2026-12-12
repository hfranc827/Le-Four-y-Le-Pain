package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.request.ActualizarEstadoPedidoRequest;
import com.ventacomida.backend.dto.response.PedidoDetalleCompletoResponse;
import com.ventacomida.backend.dto.response.PedidoResumenResponse;
import com.ventacomida.backend.enums.EstadoPedido;
import com.ventacomida.backend.security.SecurityUtils;
import com.ventacomida.backend.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin/pedidos")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class AdminPedidoController {

    private final PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<Page<PedidoResumenResponse>> listar(
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @RequestParam(required = false) Long clienteId,
            @PageableDefault(size = 20, sort = "fechaCreacion", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(pedidoService.listarPedidosAdmin(estado, desde, hasta, clienteId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoDetalleCompletoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.obtenerPedidoAdmin(id));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<PedidoDetalleCompletoResponse> actualizarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarEstadoPedidoRequest request
    ) {
        return ResponseEntity.ok(
                pedidoService.actualizarEstado(id, SecurityUtils.getCurrentUserId(), request)
        );
    }
}
