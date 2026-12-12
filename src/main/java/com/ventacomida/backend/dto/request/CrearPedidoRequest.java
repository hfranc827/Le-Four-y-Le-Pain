package com.ventacomida.backend.dto.request;

import com.ventacomida.backend.enums.ModalidadEntrega;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearPedidoRequest(
        @NotNull(message = "La modalidad de entrega es obligatoria")
        ModalidadEntrega modalidadEntrega,

        Long direccionId,

        @Size(max = 255, message = "La dirección de entrega no puede exceder 255 caracteres")
        String direccionCompleta,

        @Size(max = 255, message = "La referencia no puede exceder 255 caracteres")
        String referenciaEntrega,

        boolean guardarDireccion,

        @Size(max = 60, message = "El alias de dirección no puede exceder 60 caracteres")
        String aliasDireccion,

        @Size(max = 50, message = "El código promocional no puede exceder 50 caracteres")
        String codigoPromocion,

        @Size(max = 300, message = "Las observaciones no pueden exceder 300 caracteres")
        String observaciones
) {
}
