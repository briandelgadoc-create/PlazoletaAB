package com.plazoleta.usuarios.infrastructure.out.jpa.mapper;

import com.plazoleta.usuarios.domain.model.Rol;
import com.plazoleta.usuarios.domain.model.Usuario;
import com.plazoleta.usuarios.infrastructure.out.jpa.entity.RolEntity;
import com.plazoleta.usuarios.infrastructure.out.jpa.entity.UsuarioEntity;
import org.springframework.stereotype.Component;

@Component
public class UsuarioEntityMapper {

    public UsuarioEntity toEntity(Usuario u) {
        UsuarioEntity e = new UsuarioEntity();
        e.setId(u.getId());
        e.setNombre(u.getNombre());
        e.setApellido(u.getApellido());
        e.setNumeroDocumento(u.getDocumento());
        e.setCelular(u.getCelular());
        e.setFechaNacimiento(u.getFechaNacimiento());
        e.setCorreo(u.getCorreo());
        e.setClave(u.getClave());
        RolEntity rol = new RolEntity();
        rol.setId(u.getRol().getId());
        rol.setNombre(u.getRol().getNombre());
        e.setRol(rol);
        return e;
    }

    public Usuario toDomain(UsuarioEntity e) {
        Rol rol = new Rol(e.getRol().getId(), e.getRol().getNombre());
        return new Usuario(e.getId(), e.getNombre(), e.getApellido(), e.getNumeroDocumento(), e.getCelular(),
                e.getFechaNacimiento(), e.getCorreo(), e.getClave(), rol);
    }
}
