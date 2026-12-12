package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.PromocionRequest;
import com.ventacomida.backend.dto.response.PromocionEvaluacionResponse;
import com.ventacomida.backend.dto.response.PromocionResponse;
import com.ventacomida.backend.entity.CarritoItem;
import com.ventacomida.backend.entity.Categoria;
import com.ventacomida.backend.entity.Producto;
import com.ventacomida.backend.entity.Promocion;
import com.ventacomida.backend.enums.TipoDescuento;
import com.ventacomida.backend.exception.BadRequestException;
import com.ventacomida.backend.exception.ConflictException;
import com.ventacomida.backend.exception.ResourceNotFoundException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.CategoriaRepository;
import com.ventacomida.backend.repository.ProductoRepository;
import com.ventacomida.backend.repository.PromocionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PromocionService {

    private final PromocionRepository promocionRepository;
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final DtoMapper dtoMapper;

    @Transactional(readOnly = true)
    public List<PromocionResponse> listarTodas() {
        return promocionRepository.findAll().stream()
                .map(p -> promocionRepository.findWithAlcanceById(p.getId()).orElse(p))
                .map(dtoMapper::toPromocionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PromocionResponse> listarVigentes() {
        return promocionRepository.findVigentes(LocalDateTime.now()).stream()
                .map(dtoMapper::toPromocionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PromocionResponse obtenerPorId(Long id) {
        return dtoMapper.toPromocionResponse(buscarConAlcancePorId(id));
    }

    @Transactional
    public PromocionResponse crear(PromocionRequest request) {
        validarDatosPromocion(request, null);

        Promocion promocion = Promocion.builder()
                .nombre(request.nombre().trim())
                .descripcion(request.descripcion() != null ? request.descripcion().trim() : null)
                .codigo(normalizarCodigo(request.codigo()))
                .tipoDescuento(request.tipoDescuento())
                .valorDescuento(request.valorDescuento())
                .montoMinimo(request.montoMinimo() != null ? request.montoMinimo() : BigDecimal.ZERO)
                .fechaInicio(request.fechaInicio())
                .fechaFin(request.fechaFin())
                .activa(request.activa() == null || request.activa())
                .productosAplicables(resolverProductos(request.productoIds()))
                .categoriasAplicables(resolverCategorias(request.categoriaIds()))
                .build();

        return dtoMapper.toPromocionResponse(promocionRepository.save(promocion));
    }

    @Transactional
    public PromocionResponse actualizar(Long id, PromocionRequest request) {
        Promocion promocion = buscarConAlcancePorId(id);
        validarDatosPromocion(request, id);

        promocion.setNombre(request.nombre().trim());
        promocion.setDescripcion(request.descripcion() != null ? request.descripcion().trim() : null);
        promocion.setCodigo(normalizarCodigo(request.codigo()));
        promocion.setTipoDescuento(request.tipoDescuento());
        promocion.setValorDescuento(request.valorDescuento());
        promocion.setMontoMinimo(request.montoMinimo() != null ? request.montoMinimo() : BigDecimal.ZERO);
        promocion.setFechaInicio(request.fechaInicio());
        promocion.setFechaFin(request.fechaFin());
        if (request.activa() != null) {
            promocion.setActiva(request.activa());
        }
        if (request.productoIds() != null) {
            promocion.setProductosAplicables(resolverProductos(request.productoIds()));
        }
        if (request.categoriaIds() != null) {
            promocion.setCategoriasAplicables(resolverCategorias(request.categoriaIds()));
        }

        return dtoMapper.toPromocionResponse(promocionRepository.save(promocion));
    }

    @Transactional
    public PromocionResponse cambiarEstado(Long id, boolean activa) {
        Promocion promocion = buscarConAlcancePorId(id);
        promocion.setActiva(activa);
        return dtoMapper.toPromocionResponse(promocionRepository.save(promocion));
    }

    @Transactional(readOnly = true)
    public ResultadoPromocion evaluarParaCarrito(String codigoPromocion, Collection<CarritoItem> items, BigDecimal subtotalCarrito, boolean exigirCodigoValido) {
        if (items == null || items.isEmpty() || subtotalCarrito.compareTo(BigDecimal.ZERO) <= 0) {
            return ResultadoPromocion.sinPromocion();
        }

        LocalDateTime ahora = LocalDateTime.now();
        String codigoNormalizado = normalizarCodigo(codigoPromocion);

        if (codigoNormalizado != null) {
            Promocion promo = promocionRepository.findByCodigoIgnoreCase(codigoNormalizado)
                    .orElseThrow(() -> new BadRequestException("El código promocional no existe"));
            BigDecimal descuento = calcularDescuentoSiCumple(promo, items, subtotalCarrito, ahora, true);
            return new ResultadoPromocion(promo, descuento);
        }

        if (exigirCodigoValido) {
            return ResultadoPromocion.sinPromocion();
        }

        List<Promocion> vigentes = promocionRepository.findVigentes(ahora);
        Promocion mejorPromo = null;
        BigDecimal mejorDescuento = BigDecimal.ZERO;

        for (Promocion promo : vigentes) {
            if (promo.getCodigo() != null) {
                continue;
            }
            BigDecimal descuento = calcularDescuentoSiCumple(promo, items, subtotalCarrito, ahora, false);
            if (descuento.compareTo(mejorDescuento) > 0) {
                mejorDescuento = descuento;
                mejorPromo = promo;
            }
        }

        return mejorPromo != null
                ? new ResultadoPromocion(mejorPromo, mejorDescuento)
                : ResultadoPromocion.sinPromocion();
    }

    @Transactional(readOnly = true)
    public PromocionEvaluacionResponse validarCodigoParaVista(String codigo, Collection<CarritoItem> items, BigDecimal subtotalCarrito) {
        String codigoNormalizado = normalizarCodigo(codigo);
        if (codigoNormalizado == null) {
            throw new BadRequestException("Debe ingresar un código promocional");
        }
        ResultadoPromocion resultado = evaluarParaCarrito(codigoNormalizado, items, subtotalCarrito, true);
        return new PromocionEvaluacionResponse(
                true,
                dtoMapper.toPromocionResponse(resultado.promocion()),
                resultado.descuento(),
                "Promoción aplicada correctamente"
        );
    }

    private BigDecimal calcularDescuentoSiCumple(
            Promocion promo,
            Collection<CarritoItem> items,
            BigDecimal subtotalCarrito,
            LocalDateTime ahora,
            boolean lanzarSiFalla
    ) {
        if (!promo.isActiva() || ahora.isBefore(promo.getFechaInicio()) || ahora.isAfter(promo.getFechaFin())) {
            if (lanzarSiFalla) {
                throw new BadRequestException("La promoción no se encuentra vigente");
            }
            return BigDecimal.ZERO;
        }

        if (subtotalCarrito.compareTo(promo.getMontoMinimo()) < 0) {
            if (lanzarSiFalla) {
                throw new BadRequestException("El pedido debe alcanzar un monto mínimo de " + promo.getMontoMinimo() + " para aplicar esta promoción");
            }
            return BigDecimal.ZERO;
        }

        BigDecimal baseAplicable = calcularBaseAplicable(promo, items, subtotalCarrito);
        if (baseAplicable.compareTo(BigDecimal.ZERO) <= 0) {
            if (lanzarSiFalla) {
                throw new BadRequestException("Ningún producto del carrito cumple con las condiciones de la promoción");
            }
            return BigDecimal.ZERO;
        }

        BigDecimal descuento;
        if (promo.getTipoDescuento() == TipoDescuento.PORCENTAJE) {
            descuento = baseAplicable
                    .multiply(promo.getValorDescuento())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            descuento = promo.getValorDescuento();
        }

        return descuento.min(baseAplicable).min(subtotalCarrito);
    }

    private BigDecimal calcularBaseAplicable(Promocion promo, Collection<CarritoItem> items, BigDecimal subtotalCarrito) {
        boolean sinRestriccionProductos = promo.getProductosAplicables().isEmpty();
        boolean sinRestriccionCategorias = promo.getCategoriasAplicables().isEmpty();
        if (sinRestriccionProductos && sinRestriccionCategorias) {
            return subtotalCarrito;
        }

        Set<Long> prodIds = new HashSet<>();
        promo.getProductosAplicables().forEach(p -> prodIds.add(p.getId()));
        Set<Long> catIds = new HashSet<>();
        promo.getCategoriasAplicables().forEach(c -> catIds.add(c.getId()));

        BigDecimal base = BigDecimal.ZERO;
        for (CarritoItem item : items) {
            Producto prod = item.getProducto();
            boolean aplica = prodIds.contains(prod.getId()) || catIds.contains(prod.getCategoria().getId());
            if (aplica) {
                BigDecimal unitario = prod.getPrecio().add(
                        item.getOpcionesSeleccionadas().stream()
                                .map(o -> o.getPrecioAdicional())
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                );
                base = base.add(unitario.multiply(BigDecimal.valueOf(item.getCantidad())));
            }
        }
        return base;
    }

    private void validarDatosPromocion(PromocionRequest request, Long excludeId) {
        if (!request.fechaFin().isAfter(request.fechaInicio())) {
            throw new BadRequestException("La fecha de finalización debe ser posterior a la fecha de inicio");
        }
        if (request.tipoDescuento() == TipoDescuento.PORCENTAJE
                && request.valorDescuento().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BadRequestException("El descuento porcentual no puede superar el 100%");
        }
        String codigo = normalizarCodigo(request.codigo());
        if (codigo != null) {
            boolean existe = excludeId == null
                    ? promocionRepository.existsByCodigoIgnoreCase(codigo)
                    : promocionRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, excludeId);
            if (existe) {
                throw new ConflictException("Ya existe una promoción con el código " + codigo);
            }
        }
    }

    private String normalizarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        return codigo.trim().toUpperCase();
    }

    private Set<Producto> resolverProductos(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new LinkedHashSet<>();
        }
        List<Producto> encontrados = productoRepository.findAllById(ids);
        if (encontrados.size() != ids.size()) {
            throw new BadRequestException("Uno o más productos indicados en la promoción no existen");
        }
        return new LinkedHashSet<>(encontrados);
    }

    private Set<Categoria> resolverCategorias(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new LinkedHashSet<>();
        }
        List<Categoria> encontradas = categoriaRepository.findAllById(ids);
        if (encontradas.size() != ids.size()) {
            throw new BadRequestException("Una o más categorías indicadas en la promoción no existen");
        }
        return new LinkedHashSet<>(encontradas);
    }

    private Promocion buscarConAlcancePorId(Long id) {
        return promocionRepository.findWithAlcanceById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promoción no encontrada"));
    }

    public record ResultadoPromocion(Promocion promocion, BigDecimal descuento) {
        public static ResultadoPromocion sinPromocion() {
            return new ResultadoPromocion(null, BigDecimal.ZERO);
        }
    }
}
