package com.plazoleta.plazoleta.domain.model;

import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;

/** Datos para crear la cuenta de un empleado (el microservicio de Usuarios valida el detalle). */
public class DatosEmpleado {
    private final String nombre;
    private final String apellido;
    private final String documento;
    private final String celular;
    private final String correo;
    private final String clave;

    public DatosEmpleado(String nombre, String apellido, String documento, String celular, String correo,
                         String clave) {
        exigirTexto(nombre, "El nombre es obligatorio");
        exigirTexto(apellido, "El apellido es obligatorio");
        exigirTexto(documento, "El documento de identidad es obligatorio");
        exigirTexto(celular, "El celular es obligatorio");
        exigirTexto(correo, "El correo es obligatorio");
        exigirTexto(clave, "La clave es obligatoria");
        this.nombre = nombre;
        this.apellido = apellido;
        this.documento = documento;
        this.celular = celular;
        this.correo = correo;
        this.clave = clave;
    }

    private static void exigirTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) throw new DatosInvalidosException(mensaje);
    }

    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getDocumento() { return documento; }
    public String getCelular() { return celular; }
    public String getCorreo() { return correo; }
    public String getClave() { return clave; }
}
