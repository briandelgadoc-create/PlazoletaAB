package com.plazoleta.trazabilidad.domain.model;

/** Tiempo medio de los pedidos entregados por un empleado. */
public record RankingEmpleado(Long idEmpleado, double tiempoMedioSegundos, long pedidosEntregados) {
}
