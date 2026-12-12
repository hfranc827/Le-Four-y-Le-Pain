package com.ventacomida.backend.service;

import com.ventacomida.backend.entity.*;
import com.ventacomida.backend.enums.TipoDescuento;
import com.ventacomida.backend.exception.BadRequestException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.CategoriaRepository;
import com.ventacomida.backend.repository.ProductoRepository;
import com.ventacomida.backend.repository.PromocionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromocionServiceTest {

    @Mock
    private PromocionRepository promocionRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Spy
    private DtoMapper dtoMapper = new DtoMapper();

    @InjectMocks
    private PromocionService promocionService;

    private List<CarritoItem> items;

    @BeforeEach
    void setUp() {
        Categoria cat = Categoria.builder().id(1L).nombre("Pizzas").activa(true).build();
        Producto prod = Producto.builder().id(10L).categoria(cat).nombre("Pizza").precio(new BigDecimal("40.00")).build();
        items = List.of(CarritoItem.builder().id(100L).producto(prod).cantidad(2).build());
    }

    @Test
    void aplicaPromocionPorCodigoPorcentualCuandoCumpleCondiciones() {
        Promocion promo = Promocion.builder()
                .id(1L)
                .nombre("20% Off")
                .codigo("PIZZA20")
                .tipoDescuento(TipoDescuento.PORCENTAJE)
                .valorDescuento(new BigDecimal("20.00"))
                .montoMinimo(new BigDecimal("50.00"))
                .fechaInicio(LocalDateTime.now().minusDays(1))
                .fechaFin(LocalDateTime.now().plusDays(1))
                .activa(true)
                .build();

        when(promocionRepository.findByCodigoIgnoreCase("PIZZA20")).thenReturn(Optional.of(promo));

        var resultado = promocionService.evaluarParaCarrito("pizza20", items, new BigDecimal("80.00"), true);

        assertEquals(new BigDecimal("16.00"), resultado.descuento());
        assertEquals("PIZZA20", resultado.promocion().getCodigo());
    }

    @Test
    void rechazaPromocionCuandoNoAlcanzaMontoMinimo() {
        Promocion promo = Promocion.builder()
                .id(2L)
                .nombre("Descuento Alto")
                .codigo("MIN100")
                .tipoDescuento(TipoDescuento.MONTO_FIJO)
                .valorDescuento(new BigDecimal("15.00"))
                .montoMinimo(new BigDecimal("100.00"))
                .fechaInicio(LocalDateTime.now().minusDays(1))
                .fechaFin(LocalDateTime.now().plusDays(1))
                .activa(true)
                .build();

        when(promocionRepository.findByCodigoIgnoreCase("MIN100")).thenReturn(Optional.of(promo));

        assertThrows(BadRequestException.class,
                () -> promocionService.evaluarParaCarrito("MIN100", items, new BigDecimal("80.00"), true));
    }

    @Test
    void seleccionaMejorPromocionAutomaticaVigente() {
        Promocion promoAuto = Promocion.builder()
                .id(3L)
                .nombre("Promo Automática")
                .codigo(null)
                .tipoDescuento(TipoDescuento.MONTO_FIJO)
                .valorDescuento(new BigDecimal("12.00"))
                .montoMinimo(new BigDecimal("30.00"))
                .fechaInicio(LocalDateTime.now().minusDays(1))
                .fechaFin(LocalDateTime.now().plusDays(1))
                .activa(true)
                .build();

        when(promocionRepository.findVigentes(any())).thenReturn(List.of(promoAuto));

        var resultado = promocionService.evaluarParaCarrito(null, items, new BigDecimal("80.00"), false);

        assertEquals(new BigDecimal("12.00"), resultado.descuento());
        assertNotNull(resultado.promocion());
    }
}
