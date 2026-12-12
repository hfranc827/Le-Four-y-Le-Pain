package com.ventacomida.backend.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EstadoPedidoTest {

    @Test
    void flujoValidoParaDeliveryIncluyeEnCamino() {
        assertTrue(EstadoPedido.PENDIENTE_CONFIRMACION.puedeTransicionarA(EstadoPedido.CONFIRMADO, ModalidadEntrega.DELIVERY));
        assertTrue(EstadoPedido.CONFIRMADO.puedeTransicionarA(EstadoPedido.EN_PREPARACION, ModalidadEntrega.DELIVERY));
        assertTrue(EstadoPedido.EN_PREPARACION.puedeTransicionarA(EstadoPedido.LISTO_PARA_ENTREGA, ModalidadEntrega.DELIVERY));
        assertTrue(EstadoPedido.LISTO_PARA_ENTREGA.puedeTransicionarA(EstadoPedido.EN_CAMINO, ModalidadEntrega.DELIVERY));
        assertTrue(EstadoPedido.EN_CAMINO.puedeTransicionarA(EstadoPedido.ENTREGADO, ModalidadEntrega.DELIVERY));
    }

    @Test
    void recojoLocalNoPuedePasarAEnCaminoPeroSiAEntregado() {
        assertFalse(EstadoPedido.LISTO_PARA_ENTREGA.puedeTransicionarA(EstadoPedido.EN_CAMINO, ModalidadEntrega.RECOJO_LOCAL));
        assertTrue(EstadoPedido.LISTO_PARA_ENTREGA.puedeTransicionarA(EstadoPedido.ENTREGADO, ModalidadEntrega.RECOJO_LOCAL));
    }

    @Test
    void pedidoEntregadoOCanceladoNoPuedeRetroceder() {
        assertFalse(EstadoPedido.ENTREGADO.puedeTransicionarA(EstadoPedido.EN_PREPARACION, ModalidadEntrega.DELIVERY));
        assertFalse(EstadoPedido.ENTREGADO.puedeTransicionarA(EstadoPedido.CANCELADO, ModalidadEntrega.DELIVERY));
        assertFalse(EstadoPedido.CANCELADO.puedeTransicionarA(EstadoPedido.CONFIRMADO, ModalidadEntrega.RECOJO_LOCAL));
    }
}
