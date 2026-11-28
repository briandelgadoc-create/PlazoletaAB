package com.plazoleta.plazoleta.domain.exception;

public class PlatoNoEncontradoException extends RuntimeException {
    public PlatoNoEncontradoException(Long id) {
        super("Plato no encontrado: " + id);
    }
}
