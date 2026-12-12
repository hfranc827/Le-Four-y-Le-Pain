package com.ventacomida.backend.dto.request;

import com.ventacomida.backend.enums.TipoDescuento;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

public record PromocionRequest(
        @NotBlank(message = "El nombre de la promoción es obligatorio")
        @Size(max = 120, message = "El nombre no puede exceder 120 caracteres")
        String nombre,

        @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
        String descripcion,

        @Size(max = 50, message = "El código promocional no puede exceder 50 caracteres")
        String codigo,

        @NotNull(message = "El tipo de descuento es obligatorio")
        TipoDescuento tipoDescuento,

        @NotNull(message = "El valor del descuento es obligatorio")
        @DecimalMin(value = "0.01", message = "El valor del descuento debe ser mayor que cero")
        BigDecimal valorDescuento,

        @DecimalMin(value = "0.00", message = "El monto mínimo no puede ser negativo")
        BigDecimal montoMinimo,

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDateTime fechaInicio,

        @NotNull(message = "La fecha de finalización es obligatoria")
        LocalDateTime fechaFin,

        Boolean activa,
        Set<Long> productoIds,
        Set<Long> categoriaIds
) {
}
