package com.plazoleta.trazabilidad.application.dto;

public record LogRequestDto(
        Long idPedido,
        Long idCliente,
        Long idRestaurante,
        Long idPropietario,
        Long idEmpleado,
        String estadoAnterior,
        String estadoNuevo) {
}
