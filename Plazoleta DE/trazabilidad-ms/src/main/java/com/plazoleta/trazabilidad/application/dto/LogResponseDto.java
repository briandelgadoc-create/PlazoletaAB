package com.plazoleta.trazabilidad.application.dto;

import java.time.LocalDateTime;

public record LogResponseDto(
        String id,
        Long idPedido,
        Long idCliente,
        Long idRestaurante,
        Long idEmpleado,
        String estadoAnterior,
        String estadoNuevo,
        LocalDateTime fecha,
        Long segundosEnEstadoAnterior) {
}
