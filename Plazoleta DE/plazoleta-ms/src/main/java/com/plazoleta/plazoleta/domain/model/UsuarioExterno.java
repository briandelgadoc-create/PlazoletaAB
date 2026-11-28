package com.plazoleta.plazoleta.domain.model;

/** Datos de un usuario que vive en el microservicio de Usuarios. */
public class UsuarioExterno {
    private final Long id;
    private final String nombre;
    private final String apellido;
    private final String celular;
    private final String correo;
    private final String rol;

    public UsuarioExterno(Long id, String nombre, String apellido, String celular, String correo, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.celular = celular;
        this.correo = correo;
        this.rol = rol;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getCelular() { return celular; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
}
