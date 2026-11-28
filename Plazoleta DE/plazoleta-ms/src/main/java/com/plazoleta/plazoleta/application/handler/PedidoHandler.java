package com.plazoleta.plazoleta.application.handler;

import com.plazoleta.plazoleta.application.dto.PaginaResponse;
import com.plazoleta.plazoleta.application.dto.PedidoEntregaRequest;
import com.plazoleta.plazoleta.application.dto.PedidoRequest;
import com.plazoleta.plazoleta.application.dto.PedidoResponse;
import com.plazoleta.plazoleta.application.mapper.PedidoDtoMapper;
import com.plazoleta.plazoleta.domain.api.PedidoServicePort;
import com.plazoleta.plazoleta.domain.model.EstadoPedido;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * La transacción abarca el caso de uso completo: si falla el envío del SMS (HU 14),
 * el cambio de estado del pedido se revierte.
 */
@Service
@Transactional
public class PedidoHandler {

    private final PedidoServicePort pedidoServicePort;
    private final PedidoDtoMapper mapper;

    public PedidoHandler(PedidoServicePort pedidoServicePort, PedidoDtoMapper mapper) {
        this.pedidoServicePort = pedidoServicePort;
        this.mapper = mapper;
    }

    public PedidoResponse crear(PedidoRequest request) {
        return mapper.toResponse(pedidoServicePort.crear(request.idRestaurante(), mapper.toPlatos(request)));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<PedidoResponse> listarPorEstado(EstadoPedido estado, int pagina, int tamanio) {
        return PaginaResponse.de(pedidoServicePort.listarPorEstado(estado, pagina, tamanio), mapper::toResponse);
    }

    public PedidoResponse asignarse(Long idPedido) {
        return mapper.toResponse(pedidoServicePort.asignarse(idPedido));
    }

    public PedidoResponse notificarListo(Long idPedido) {
        return mapper.toResponse(pedidoServicePort.notificarListo(idPedido));
    }

    public PedidoResponse entregar(Long idPedido, PedidoEntregaRequest request) {
        return mapper.toResponse(pedidoServicePort.entregar(idPedido, request == null ? null : request.pin()));
    }

    public PedidoResponse cancelar(Long idPedido) {
        return mapper.toResponse(pedidoServicePort.cancelar(idPedido));
    }
}
