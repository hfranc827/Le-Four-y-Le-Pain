package com.ventacomida.backend.service.pago;

import com.ventacomida.backend.dto.request.ConfirmarPagoSimuladoRequest;
import com.ventacomida.backend.entity.Pago;
import com.ventacomida.backend.enums.EstadoPago;

public interface ProcesadorPago {

    String nombreProveedor();

    ResultadoProcesamiento procesar(Pago pago, ConfirmarPagoSimuladoRequest request);

    record ResultadoProcesamiento(EstadoPago estadoFinal, String mensajeResultado) {
    }
}
