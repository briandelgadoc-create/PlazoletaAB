package com.plazoleta.trazabilidad.domain.model;

/** Tiempo entre que un pedido inicia (PENDIENTE) y termina (ENTREGADO). */
public record TiempoPedido(Long idPedido, Long idEmpleado, long tiempoSegundos) {
}
