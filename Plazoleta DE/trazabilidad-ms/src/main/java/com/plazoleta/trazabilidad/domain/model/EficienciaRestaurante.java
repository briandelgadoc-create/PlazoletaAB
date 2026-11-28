package com.plazoleta.trazabilidad.domain.model;

import java.util.List;

public record EficienciaRestaurante(List<TiempoPedido> pedidos, List<RankingEmpleado> rankingEmpleados) {
}
