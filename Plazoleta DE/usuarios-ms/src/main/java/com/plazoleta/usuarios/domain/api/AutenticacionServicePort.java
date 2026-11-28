package com.plazoleta.usuarios.domain.api;

public interface AutenticacionServicePort {
    /** Devuelve el token de sesión si las credenciales son correctas. */
    String login(String correo, String clave);
}
