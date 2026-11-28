package com.plazoleta.plazoleta.domain.exception;

public class RestauranteNoEncontradoException extends RuntimeException {
    public RestauranteNoEncontradoException(Long id) {
        super("Restaurante no encontrado: " + id);
    }
}
