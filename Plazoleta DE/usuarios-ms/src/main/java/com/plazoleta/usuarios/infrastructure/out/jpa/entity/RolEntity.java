package com.plazoleta.usuarios.infrastructure.out.jpa.entity;

import com.plazoleta.usuarios.domain.model.NombreRol;
import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class RolEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private NombreRol nombre;

    private String descripcion;

    public RolEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public NombreRol getNombre() { return nombre; }
    public void setNombre(NombreRol nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
