package com.plazoleta.plazoleta.application.mapper;

import com.plazoleta.plazoleta.application.dto.PedidoPlatoResponse;
import com.plazoleta.plazoleta.application.dto.PedidoRequest;
import com.plazoleta.plazoleta.application.dto.PedidoResponse;
import com.plazoleta.plazoleta.domain.model.Pedido;
import com.plazoleta.plazoleta.domain.model.PedidoPlato;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PedidoDtoMapper {

    public List<PedidoPlato> toPlatos(PedidoRequest request) {
        if (request.platos() == null) return List.of();
        return request.platos().stream().map(p -> new PedidoPlato(p.idPlato(), p.cantidad())).toList();
    }

    public PedidoResponse toResponse(Pedido p) {
        return new PedidoResponse(p.getId(), p.getIdCliente(), p.getIdRestaurante(), p.getFecha(),
                p.getEstado().name(), p.getIdChef(),
                p.getPlatos().stream().map(i -> new PedidoPlatoResponse(i.getIdPlato(), i.getCantidad())).toList());
    }
}
