package com.plazoleta.trazabilidad.domain.spi;

import com.plazoleta.trazabilidad.domain.model.LogPedido;

import java.util.List;

/** Puerto de salida: persistencia de logs. Las listas vienen ordenadas por fecha ascendente. */
public interface ILogPersistencePort {

    LogPedido guardar(LogPedido log);

    List<LogPedido> buscarPorPedido(Long idPedido);

    List<LogPedido> buscarPorRestaurante(Long idRestaurante);
}
