package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.response.PedidoResumenResponse;
import com.ventacomida.backend.dto.response.UsuarioResponse;
import com.ventacomida.backend.service.PedidoService;
import com.ventacomida.backend.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/clientes")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class AdminClienteController {

    private final UsuarioService usuarioService;
    private final PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<Page<UsuarioResponse>> listarClientes(
            @RequestParam(required = false) String buscar,
            @PageableDefault(size = 20, sort = "nombres") Pageable pageable
    ) {
        return ResponseEntity.ok(usuarioService.listarClientes(buscar, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> obtenerCliente(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerClientePorId(id));
    }

    @GetMapping("/{id}/pedidos")
    public ResponseEntity<List<PedidoResumenResponse>> listarPedidosCliente(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.listarPedidosDeClienteAdmin(id));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo
    ) {
        return ResponseEntity.ok(usuarioService.cambiarEstadoCliente(id, activo));
    }
}
