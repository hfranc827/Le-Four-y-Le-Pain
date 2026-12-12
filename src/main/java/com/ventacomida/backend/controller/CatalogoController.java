package com.ventacomida.backend.controller;

import com.ventacomida.backend.dto.response.*;
import com.ventacomida.backend.service.CategoriaService;
import com.ventacomida.backend.service.ConfiguracionNegocioService;
import com.ventacomida.backend.service.ProductoService;
import com.ventacomida.backend.service.PromocionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogoController {

    private final CategoriaService categoriaService;
    private final ProductoService productoService;
    private final PromocionService promocionService;
    private final ConfiguracionNegocioService configuracionNegocioService;

    @GetMapping("/categorias")
    public ResponseEntity<List<CategoriaResponse>> listarCategoriasActivas() {
        return ResponseEntity.ok(categoriaService.listarActivas());
    }

    @GetMapping("/catalogo/productos")
    public ResponseEntity<Page<ProductoResumenResponse>> buscarProductos(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(required = false) Boolean destacado,
            @PageableDefault(size = 12, sort = "nombre") Pageable pageable
    ) {
        return ResponseEntity.ok(
                productoService.buscarCatalogo(nombre, categoriaId, precioMin, precioMax, destacado, pageable)
        );
    }

    @GetMapping("/catalogo/productos/destacados")
    public ResponseEntity<List<ProductoResumenResponse>> listarDestacados() {
        return ResponseEntity.ok(productoService.listarDestacados());
    }

    @GetMapping("/catalogo/productos/{id}")
    public ResponseEntity<ProductoDetalleResponse> obtenerDetalleProducto(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerDetallePublico(id));
    }

    @GetMapping("/promociones/vigentes")
    public ResponseEntity<List<PromocionResponse>> listarPromocionesVigentes() {
        return ResponseEntity.ok(promocionService.listarVigentes());
    }

    @GetMapping("/negocio")
    public ResponseEntity<ConfiguracionNegocioResponse> obtenerInfoNegocio() {
        return ResponseEntity.ok(configuracionNegocioService.obtener());
    }
}
