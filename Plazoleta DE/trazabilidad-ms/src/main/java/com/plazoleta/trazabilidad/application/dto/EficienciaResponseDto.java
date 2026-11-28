package com.plazoleta.trazabilidad.application.dto;

import java.util.List;

public record EficienciaResponseDto(List<TiempoPedidoDto> pedidos, List<RankingEmpleadoDto> rankingEmpleados) {

    public record TiempoPedidoDto(Long idPedido, Long idEmpleado, long tiempoSegundos) {
    }

    public record RankingEmpleadoDto(Long idEmpleado, double tiempoMedioSegundos, long pedidosEntregados) {
    }
}
