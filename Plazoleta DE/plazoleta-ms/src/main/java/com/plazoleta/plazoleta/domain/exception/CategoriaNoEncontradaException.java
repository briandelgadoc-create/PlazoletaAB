package com.plazoleta.plazoleta.domain.exception;

public class CategoriaNoEncontradaException extends RuntimeException {
    public CategoriaNoEncontradaException(Long id) {
        super("Categoría no encontrada: " + id);
    }
}
