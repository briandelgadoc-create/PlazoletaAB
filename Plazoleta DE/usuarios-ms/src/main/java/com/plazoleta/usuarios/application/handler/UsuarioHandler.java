package com.plazoleta.usuarios.application.handler;

import com.plazoleta.usuarios.application.dto.RolUsuarioResponse;
import com.plazoleta.usuarios.application.dto.UsuarioRequest;
import com.plazoleta.usuarios.application.dto.UsuarioResponse;
import com.plazoleta.usuarios.application.mapper.UsuarioDtoMapper;
import com.plazoleta.usuarios.domain.api.UsuarioServicePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioHandler {

    private final UsuarioServicePort usuarioServicePort;
    private final UsuarioDtoMapper mapper;

    public UsuarioHandler(UsuarioServicePort usuarioServicePort, UsuarioDtoMapper mapper) {
        this.usuarioServicePort = usuarioServicePort;
        this.mapper = mapper;
    }

    public UsuarioResponse crearPropietario(UsuarioRequest request) {
        return mapper.toResponse(usuarioServicePort.crearPropietario(mapper.toDomain(request)));
    }

    public UsuarioResponse crearEmpleado(UsuarioRequest request) {
        return mapper.toResponse(usuarioServicePort.crearEmpleado(mapper.toDomain(request)));
    }

    public UsuarioResponse crearCliente(UsuarioRequest request) {
        return mapper.toResponse(usuarioServicePort.crearCliente(mapper.toDomain(request)));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long idUsuario) {
        return mapper.toResponse(usuarioServicePort.obtenerPorId(idUsuario));
    }

    @Transactional(readOnly = true)
    public RolUsuarioResponse obtenerRol(Long idUsuario) {
        return mapper.toRolResponse(usuarioServicePort.obtenerPorId(idUsuario));
    }
}
