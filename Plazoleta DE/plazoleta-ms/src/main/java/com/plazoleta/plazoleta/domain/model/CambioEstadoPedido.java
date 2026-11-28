package com.plazoleta.plazoleta.domain.model;

/** Datos de un cambio de estado de un pedido que se envían al microservicio de Trazabilidad (HU 17). */
public record CambioEstadoPedido(Long idPedido, Long idCliente, Long idRestaurante, Long idPropietario,
                                 Long idEmpleado, EstadoPedido estadoAnterior, EstadoPedido estadoNuevo) {
}
