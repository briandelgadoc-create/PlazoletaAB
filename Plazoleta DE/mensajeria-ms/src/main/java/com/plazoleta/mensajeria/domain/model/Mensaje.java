package com.plazoleta.mensajeria.domain.model;

import com.plazoleta.mensajeria.domain.exception.DatosInvalidosException;

import java.util.regex.Pattern;

public class Mensaje {

    private static final int MAX_CARACTERES_CELULAR = 13;
    private static final int MAX_CARACTERES_TEXTO = 320;
    private static final Pattern CELULAR = Pattern.compile("^\\+?\\d+$");

    private final String celular;
    private final String texto;

    public Mensaje(String celular, String texto) {
        if (celular == null || celular.isBlank()) {
            throw new DatosInvalidosException("El celular es obligatorio");
        }
        if (celular.length() > MAX_CARACTERES_CELULAR || !CELULAR.matcher(celular).matches()) {
            throw new DatosInvalidosException(
                    "El celular debe tener máximo 13 caracteres y solo puede contener números y el símbolo +");
        }
        if (texto == null || texto.isBlank()) {
            throw new DatosInvalidosException("El mensaje es obligatorio");
        }
        if (texto.length() > MAX_CARACTERES_TEXTO) {
            throw new DatosInvalidosException("El mensaje no puede superar los 320 caracteres");
        }
        this.celular = celular;
        this.texto = texto;
    }

    public String getCelular() { return celular; }
    public String getTexto() { return texto; }
}
