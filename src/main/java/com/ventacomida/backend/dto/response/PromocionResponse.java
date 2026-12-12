package com.ventacomida.backend.dto.response;

import com.ventacomida.backend.enums.TipoDescuento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

public record PromocionResponse(
        Long id,
        String nombre,
        String descripcion,
        String codigo,
        TipoDescuento tipoDescuento,
        BigDecimal valorDescuento,
        BigDecimal montoMinimo,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        boolean activa,
        boolean vigente,
        Set<Long> productoIds,
        Set<Long> categoriaIds
) {
}
