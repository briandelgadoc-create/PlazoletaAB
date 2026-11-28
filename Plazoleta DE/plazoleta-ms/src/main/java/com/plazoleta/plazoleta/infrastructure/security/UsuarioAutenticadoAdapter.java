package com.plazoleta.plazoleta.infrastructure.security;

import com.plazoleta.plazoleta.domain.exception.AccesoDenegadoException;
import com.plazoleta.plazoleta.domain.spi.UsuarioAutenticadoPort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UsuarioAutenticadoAdapter implements UsuarioAutenticadoPort {

    @Override
    public Long obtenerId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Long id)) {
            throw new AccesoDenegadoException("No hay un usuario autenticado");
        }
        return id;
    }
}
