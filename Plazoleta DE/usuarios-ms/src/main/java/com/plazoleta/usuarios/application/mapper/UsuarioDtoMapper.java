package com.plazoleta.usuarios.application.mapper;

import com.plazoleta.usuarios.application.dto.RolUsuarioResponse;
import com.plazoleta.usuarios.application.dto.UsuarioRequest;
import com.plazoleta.usuarios.application.dto.UsuarioResponse;
import com.plazoleta.usuarios.domain.model.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioDtoMapper {

    public Usuario toDomain(UsuarioRequest r) {
        return new Usuario(null, r.nombre(), r.apellido(), r.documento(), r.celular(),
                r.fechaNacimiento(), r.correo(), r.clave(), null);
    }

    public UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getApellido(), u.getDocumento(), u.getCelular(),
                u.getFechaNacimiento(), u.getCorreo(), u.getRol().getNombre().name());
    }

    public RolUsuarioResponse toRolResponse(Usuario u) {
        return new RolUsuarioResponse(u.getId(), u.getRol().getNombre().name());
    }
}
