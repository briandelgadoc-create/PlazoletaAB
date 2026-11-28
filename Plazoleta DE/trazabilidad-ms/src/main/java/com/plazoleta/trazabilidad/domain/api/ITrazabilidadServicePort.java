package com.plazoleta.trazabilidad.domain.api;

import com.plazoleta.trazabilidad.domain.model.EficienciaRestaurante;
import com.plazoleta.trazabilidad.domain.model.LogPedido;

import java.util.List;

/** Puerto de entrada. */
public interface ITrazabilidadServicePort {

    /** HU17: registra un cambio de estado (lo invoca el microservicio Plazoleta). */
    LogPedido registrarCambioEstado(LogPedido log);

    /** HU17: el cliente consulta el historial de sus propios pedidos. */
    List<LogPedido> consultarTrazabilidadPedido(Long idPedido, Long idCliente);

    /** HU18: tiempo por pedido y ranking de empleados de un restaurante. */
    EficienciaRestaurante consultarEficiencia(Long idRestaurante);

    /** HU18: igual que la anterior, pero solo si el solicitante es el propietario del restaurante. */
    EficienciaRestaurante consultarEficiencia(Long idRestaurante, Long idPropietario);
}
