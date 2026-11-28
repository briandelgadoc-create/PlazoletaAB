package com.plazoleta.usuarios.domain.model;

import com.plazoleta.usuarios.domain.exception.DatosInvalidosException;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

public class Usuario {

    private static final int EDAD_MINIMA = 18;
    private static final int MAX_CARACTERES_CELULAR = 13;
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$");
    private static final Pattern SOLO_NUMEROS = Pattern.compile("^\\d+$");
    private static final Pattern CELULAR = Pattern.compile("^\\+?\\d+$");

    private final Long id;
    private final String nombre;
    private final String apellido;
    private final String documento;
    private final String celular;
    private final LocalDate fechaNacimiento;
    private final String correo;
    private String clave;
    private Rol rol;

    public Usuario(Long id, String nombre, String apellido, String documento, String celular,
                   LocalDate fechaNacimiento, String correo, String clave, Rol rol) {
        exigirTexto(nombre, "El nombre es obligatorio");
        exigirTexto(apellido, "El apellido es obligatorio");
        exigirTexto(documento, "El documento de identidad es obligatorio");
        exigirTexto(celular, "El celular es obligatorio");
        exigirTexto(correo, "El correo es obligatorio");
        exigirTexto(clave, "La clave es obligatoria");
        if (!SOLO_NUMEROS.matcher(documento).matches()) {
            throw new DatosInvalidosException("El documento de identidad debe ser únicamente numérico");
        }
        if (celular.length() > MAX_CARACTERES_CELULAR || !CELULAR.matcher(celular).matches()) {
            throw new DatosInvalidosException(
                    "El celular debe tener máximo 13 caracteres y solo puede contener números y el símbolo +");
        }
        if (!CORREO.matcher(correo).matches()) {
            throw new DatosInvalidosException("El correo no tiene una estructura válida");
        }
        if (fechaNacimiento != null && fechaNacimiento.isAfter(LocalDate.now())) {
            throw new DatosInvalidosException("La fecha de nacimiento no puede ser futura");
        }
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.documento = documento;
        this.celular = celular;
        this.fechaNacimiento = fechaNacimiento;
        this.correo = correo;
        this.clave = clave;
        this.rol = rol;
    }

    private static void exigirTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) throw new DatosInvalidosException(mensaje);
    }

    public boolean esMayorDeEdad() {
        return fechaNacimiento != null && Period.between(fechaNacimiento, LocalDate.now()).getYears() >= EDAD_MINIMA;
    }

    public void asignarRol(Rol rol) { this.rol = rol; }

    public void asignarClave(String claveCifrada) { this.clave = claveCifrada; }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getDocumento() { return documento; }
    public String getCelular() { return celular; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public String getCorreo() { return correo; }
    public String getClave() { return clave; }
    public Rol getRol() { return rol; }
}
