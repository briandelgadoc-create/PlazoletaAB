package com.plazoleta.mensajeria.domain.exception;

public class EnvioMensajeException extends RuntimeException {
    public EnvioMensajeException(String mensaje) {
        super(mensaje);
    }
}
