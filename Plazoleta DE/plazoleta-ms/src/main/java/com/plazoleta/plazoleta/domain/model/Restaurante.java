package com.plazoleta.plazoleta.domain.model;

import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;

import java.util.regex.Pattern;

public class Restaurante {

    private static final int MAX_CARACTERES_TELEFONO = 13;
    private static final Pattern SOLO_NUMEROS = Pattern.compile("^\\d+$");
    private static final Pattern TELEFONO = Pattern.compile("^\\+?\\d+$");

    private final Long id;
    private final String nombre;
    private final String nit;
    private final String direccion;
    private final String telefono;
    private final String urlLogo;
    private final Long idPropietario;

    public Restaurante(Long id, String nombre, String nit, String direccion, String telefono, String urlLogo,
                       Long idPropietario) {
        exigirTexto(nombre, "El nombre del restaurante es obligatorio");
        exigirTexto(nit, "El NIT es obligatorio");
        exigirTexto(direccion, "La dirección es obligatoria");
        exigirTexto(telefono, "El teléfono es obligatorio");
        exigirTexto(urlLogo, "La URL del logo es obligatoria");
        if (idPropietario == null) {
            throw new DatosInvalidosException("El id del propietario es obligatorio");
        }
        if (SOLO_NUMEROS.matcher(nombre.trim()).matches()) {
            throw new DatosInvalidosException("El nombre del restaurante no puede contener solo números");
        }
        if (!SOLO_NUMEROS.matcher(nit).matches()) {
            throw new DatosInvalidosException("El NIT debe ser únicamente numérico");
        }
        if (telefono.length() > MAX_CARACTERES_TELEFONO || !TELEFONO.matcher(telefono).matches()) {
            throw new DatosInvalidosException(
                    "El teléfono debe tener máximo 13 caracteres y solo puede contener números y el símbolo +");
        }
        this.id = id;
        this.nombre = nombre;
        this.nit = nit;
        this.direccion = direccion;
        this.telefono = telefono;
        this.urlLogo = urlLogo;
        this.idPropietario = idPropietario;
    }

    private static void exigirTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) throw new DatosInvalidosException(mensaje);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getNit() { return nit; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
    public String getUrlLogo() { return urlLogo; }
    public Long getIdPropietario() { return idPropietario; }
}
