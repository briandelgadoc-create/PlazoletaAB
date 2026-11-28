package com.plazoleta.plazoleta.domain.model;

import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;

public final class Paginacion {

    private static final int TAMANIO_MAXIMO = 100;

    private Paginacion() {
    }

    public static void validar(int pagina, int tamanio) {
        if (pagina < 0) {
            throw new DatosInvalidosException("La página debe ser mayor o igual a 0");
        }
        if (tamanio < 1 || tamanio > TAMANIO_MAXIMO) {
            throw new DatosInvalidosException("El tamaño de página debe estar entre 1 y " + TAMANIO_MAXIMO);
        }
    }
}
