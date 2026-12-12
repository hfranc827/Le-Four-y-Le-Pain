package com.ventacomida.backend.dto.request;

import jakarta.validation.constraints.Size;

public record ConfirmarPagoSimuladoRequest(
        boolean exitoso,

        @Size(max = 255, message = "El motivo de simulación no puede exceder 255 caracteres")
        String motivoSimulacion
) {
}
