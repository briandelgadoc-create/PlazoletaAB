package com.plazoleta.plazoleta.domain.model;

import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;

public class PedidoPlato {
    private final Long idPlato;
    private final int cantidad;

    public PedidoPlato(Long idPlato, int cantidad) {
        if (idPlato == null) {
            throw new DatosInvalidosException("El id del plato es obligatorio");
        }
        if (cantidad <= 0) {
            throw new DatosInvalidosException("La cantidad de cada plato debe ser mayor a 0");
        }
        this.idPlato = idPlato;
        this.cantidad = cantidad;
    }

    public Long getIdPlato() { return idPlato; }
    public int getCantidad() { return cantidad; }
}
