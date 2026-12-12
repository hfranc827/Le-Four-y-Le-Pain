package com.ventacomida.backend.service.pago;

import com.ventacomida.backend.dto.request.ConfirmarPagoSimuladoRequest;
import com.ventacomida.backend.entity.Pago;
import com.ventacomida.backend.enums.EstadoPago;
import org.springframework.stereotype.Component;

@Component
public class SimuladorPagoProcesador implements ProcesadorPago {

    @Override
    public String nombreProveedor() {
        return "SIMULADOR_LOCAL";
    }

    @Override
    public ResultadoProcesamiento procesar(Pago pago, ConfirmarPagoSimuladoRequest request) {
        if (request.exitoso()) {
            String msg = (request.motivoSimulacion() != null && !request.motivoSimulacion().isBlank())
                    ? request.motivoSimulacion().trim()
                    : "Pago simulado confirmado satisfactoriamente (registro de prueba)";
            return new ResultadoProcesamiento(EstadoPago.PAGADO, msg);
        }

        String msg = (request.motivoSimulacion() != null && !request.motivoSimulacion().isBlank())
                ? request.motivoSimulacion().trim()
                : "La simulación de pago no fue completada satisfactoriamente";
        return new ResultadoProcesamiento(EstadoPago.FALLIDO, msg);
    }
}
