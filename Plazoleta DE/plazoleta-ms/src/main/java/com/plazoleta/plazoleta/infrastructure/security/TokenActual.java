package com.plazoleta.plazoleta.infrastructure.security;

import com.plazoleta.plazoleta.domain.exception.ServicioExternoException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Devuelve el token de la petición actual para reenviarlo a otros microservicios. */
public final class TokenActual {

    private TokenActual() {
    }

    public static String encabezado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getCredentials() == null) {
            throw new ServicioExternoException("No hay una sesión activa para comunicarse con otros servicios");
        }
        return "Bearer " + auth.getCredentials();
    }
}
