package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.EstadoPedido;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Pedido;

import java.util.Optional;

public interface PedidoPersistencePort {
    Pedido guardar(Pedido pedido);
    Optional<Pedido> buscarPorId(Long id);
    /** true si el cliente tiene un pedido PENDIENTE, EN_PREPARACION o LISTO. */
    boolean clienteTienePedidoEnCurso(Long idCliente);
    PageResult<Pedido> listarPorRestauranteYEstado(Long idRestaurante, EstadoPedido estado, int pagina, int tamanio);
}
