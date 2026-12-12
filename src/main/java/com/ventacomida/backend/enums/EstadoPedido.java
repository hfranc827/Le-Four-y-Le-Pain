package com.ventacomida.backend.enums;

import java.util.EnumSet;
import java.util.Set;

public enum EstadoPedido {
    PENDIENTE_CONFIRMACION,
    CONFIRMADO,
    EN_PREPARACION,
    LISTO_PARA_ENTREGA,
    EN_CAMINO,
    ENTREGADO,
    CANCELADO;

    public boolean puedeTransicionarA(EstadoPedido destino, ModalidadEntrega modalidad) {
        if (destino == null || destino == this) {
            return false;
        }
        if (this == ENTREGADO || this == CANCELADO) {
            return false;
        }
        if (destino == EN_CAMINO && modalidad != ModalidadEntrega.DELIVERY) {
            return false;
        }

        Set<EstadoPedido> permitidos = switch (this) {
            case PENDIENTE_CONFIRMACION -> EnumSet.of(CONFIRMADO, CANCELADO);
            case CONFIRMADO -> EnumSet.of(EN_PREPARACION, CANCELADO);
            case EN_PREPARACION -> EnumSet.of(LISTO_PARA_ENTREGA, CANCELADO);
            case LISTO_PARA_ENTREGA -> modalidad == ModalidadEntrega.DELIVERY
                    ? EnumSet.of(EN_CAMINO, CANCELADO)
                    : EnumSet.of(ENTREGADO, CANCELADO);
            case EN_CAMINO -> EnumSet.of(ENTREGADO, CANCELADO);
            case ENTREGADO, CANCELADO -> EnumSet.noneOf(EstadoPedido.class);
        };

        return permitidos.contains(destino);
    }
}
