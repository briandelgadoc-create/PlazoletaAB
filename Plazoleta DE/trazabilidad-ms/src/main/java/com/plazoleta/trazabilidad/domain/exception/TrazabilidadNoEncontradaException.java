package com.plazoleta.trazabilidad.domain.exception;

public class TrazabilidadNoEncontradaException extends DomainException {
    public TrazabilidadNoEncontradaException(Long idPedido) {
        super("No hay trazabilidad registrada para el pedido " + idPedido);
    }
}
