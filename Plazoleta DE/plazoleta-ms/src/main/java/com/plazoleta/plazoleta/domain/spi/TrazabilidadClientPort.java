package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.CambioEstadoPedido;

/** Comunicación con el microservicio de Trazabilidad. */
public interface TrazabilidadClientPort {
    void registrarCambioEstado(CambioEstadoPedido cambio);
}
