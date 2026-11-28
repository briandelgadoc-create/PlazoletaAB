package com.plazoleta.usuarios.domain.exception;

import com.plazoleta.usuarios.domain.model.NombreRol;

public class RolNoEncontradoException extends RuntimeException {
    public RolNoEncontradoException(NombreRol rol) {
        super("El rol " + rol + " no existe en el sistema");
    }
}
