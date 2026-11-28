package com.plazoleta.plazoleta.infrastructure.out.jpa.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "restaurante_empleado")
public class RestauranteEmpleadoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_restaurante", nullable = false)
    private Long idRestaurante;

    @Column(name = "id_empleado", nullable = false, unique = true)
    private Long idEmpleado;

    public RestauranteEmpleadoEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getIdRestaurante() { return idRestaurante; }
    public void setIdRestaurante(Long idRestaurante) { this.idRestaurante = idRestaurante; }
    public Long getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Long idEmpleado) { this.idEmpleado = idEmpleado; }
}
