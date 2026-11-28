package com.plazoleta.plazoleta.domain.api;

import com.plazoleta.plazoleta.domain.model.EstadoPedido;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Pedido;
import com.plazoleta.plazoleta.domain.model.PedidoPlato;

import java.util.List;

public interface PedidoServicePort {
    Pedido crear(Long idRestaurante, List<PedidoPlato> platos);
    PageResult<Pedido> listarPorEstado(EstadoPedido estado, int pagina, int tamanio);
    Pedido asignarse(Long idPedido);
    Pedido notificarListo(Long idPedido);
    Pedido entregar(Long idPedido, String pin);
    Pedido cancelar(Long idPedido);
}
