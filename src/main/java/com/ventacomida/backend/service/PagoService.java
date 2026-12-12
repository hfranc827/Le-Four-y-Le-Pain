package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.ConfirmarPagoSimuladoRequest;
import com.ventacomida.backend.dto.request.IniciarPagoSimuladoRequest;
import com.ventacomida.backend.dto.response.PagoResponse;
import com.ventacomida.backend.entity.Pago;
import com.ventacomida.backend.entity.Pedido;
import com.ventacomida.backend.enums.EstadoPago;
import com.ventacomida.backend.enums.EstadoPedido;
import com.ventacomida.backend.exception.BadRequestException;
import com.ventacomida.backend.exception.ConflictException;
import com.ventacomida.backend.exception.ForbiddenException;
import com.ventacomida.backend.exception.ResourceNotFoundException;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.PagoRepository;
import com.ventacomida.backend.service.pago.ProcesadorPago;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;
    private final PedidoService pedidoService;
    private final ProcesadorPago procesadorPago;
    private final DtoMapper dtoMapper;

    @Transactional
    public PagoResponse iniciarPagoSimulado(Long usuarioId, IniciarPagoSimuladoRequest request) {
        Pedido pedido = pedidoService.buscarConDetallesPorId(request.pedidoId());
        if (!pedido.getUsuario().getId().equals(usuarioId)) {
            throw new ForbiddenException("No tiene permiso para pagar este pedido");
        }
        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new BadRequestException("No se puede iniciar un pago para un pedido cancelado");
        }
        if (pagoRepository.existsByPedidoIdAndEstado(pedido.getId(), EstadoPago.PAGADO)) {
            throw new ConflictException("Este pedido ya cuenta con un pago simulado confirmado");
        }

        Pago pago = Pago.builder()
                .pedido(pedido)
                .monto(pedido.getTotal())
                .metodoPago(request.metodoPago())
                .estado(EstadoPago.PENDIENTE)
                .esSimulado(true)
                .proveedor(procesadorPago.nombreProveedor())
                .referenciaExterna("SIM-" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase())
                .resultadoSimulacion("Pago simulado iniciado, pendiente de confirmación")
                .fechaPago(LocalDateTime.now())
                .build();

        Pago guardado = pagoRepository.save(pago);
        log.info("Pago simulado {} iniciado para pedido {}", guardado.getReferenciaExterna(), pedido.getCodigoPedido());
        return dtoMapper.toPagoResponse(guardado);
    }

    @Transactional
    public PagoResponse confirmarPagoSimulado(Long usuarioId, Long pagoId, ConfirmarPagoSimuladoRequest request) {
        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de pago no encontrado"));

        Pedido pedido = pago.getPedido();
        if (!pedido.getUsuario().getId().equals(usuarioId)) {
            throw new ForbiddenException("No tiene permiso para confirmar este pago");
        }
        if (pedido.getEstado() == EstadoPedido.CANCELADO) {
            throw new BadRequestException("No se puede confirmar un pago de un pedido cancelado");
        }
        if (pago.getEstado() != EstadoPago.PENDIENTE) {
            throw new ConflictException("Este intento de pago ya fue procesado con estado " + pago.getEstado());
        }
        if (pagoRepository.existsByPedidoIdAndEstado(pedido.getId(), EstadoPago.PAGADO)) {
            throw new ConflictException("El pedido ya registra un pago simulado confirmado");
        }

        ProcesadorPago.ResultadoProcesamiento resultado = procesadorPago.procesar(pago, request);
        pago.setEstado(resultado.estadoFinal());
        pago.setResultadoSimulacion(resultado.mensajeResultado());
        pago.setFechaPago(LocalDateTime.now());

        Pago guardado = pagoRepository.save(pago);
        log.info("Pago simulado {} finalizado con estado={} para pedido={}",
                guardado.getReferenciaExterna(), guardado.getEstado(), pedido.getCodigoPedido());
        return dtoMapper.toPagoResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> listarPagosDeMiPedido(Long usuarioId, Long pedidoId) {
        Pedido pedido = pedidoService.buscarConDetallesPorId(pedidoId);
        if (!pedido.getUsuario().getId().equals(usuarioId)) {
            throw new ForbiddenException("No tiene permiso para consultar los pagos de este pedido");
        }
        return pagoRepository.findByPedidoIdOrderByFechaPagoDesc(pedidoId).stream()
                .map(dtoMapper::toPagoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<PagoResponse> listarPagosAdmin(EstadoPago estado, Pageable pageable) {
        Page<Pago> pagina = estado != null
                ? pagoRepository.findByEstadoOrderByFechaPagoDesc(estado, pageable)
                : pagoRepository.findAllByOrderByFechaPagoDesc(pageable);
        return pagina.map(dtoMapper::toPagoResponse);
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> listarPagosPorPedidoAdmin(Long pedidoId) {
        pedidoService.buscarConDetallesPorId(pedidoId);
        return pagoRepository.findByPedidoIdOrderByFechaPagoDesc(pedidoId).stream()
                .map(dtoMapper::toPagoResponse)
                .toList();
    }
}
