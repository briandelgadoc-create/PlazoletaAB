package com.plazoleta.usuarios.domain.model;

public class Rol {
    private final Long id;
    private final NombreRol nombre;

    public Rol(Long id, NombreRol nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public NombreRol getNombre() { return nombre; }
}
