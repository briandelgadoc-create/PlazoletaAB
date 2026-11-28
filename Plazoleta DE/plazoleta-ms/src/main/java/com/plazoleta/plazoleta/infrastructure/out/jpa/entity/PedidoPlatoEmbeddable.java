package com.plazoleta.plazoleta.infrastructure.out.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class PedidoPlatoEmbeddable {

    @Column(name = "id_plato", nullable = false)
    private Long idPlato;

    @Column(nullable = false)
    private int cantidad;

    public PedidoPlatoEmbeddable() {
    }

    public PedidoPlatoEmbeddable(Long idPlato, int cantidad) {
        this.idPlato = idPlato;
        this.cantidad = cantidad;
    }

    public Long getIdPlato() { return idPlato; }
    public void setIdPlato(Long idPlato) { this.idPlato = idPlato; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
