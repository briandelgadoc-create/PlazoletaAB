package com.plazoleta.usuarios.domain.usecase;

import com.plazoleta.usuarios.domain.api.UsuarioServicePort;
import com.plazoleta.usuarios.domain.exception.DatosInvalidosException;
import com.plazoleta.usuarios.domain.exception.RolNoEncontradoException;
import com.plazoleta.usuarios.domain.exception.UsuarioDuplicadoException;
import com.plazoleta.usuarios.domain.exception.UsuarioNoEncontradoException;
import com.plazoleta.usuarios.domain.model.NombreRol;
import com.plazoleta.usuarios.domain.model.Rol;
import com.plazoleta.usuarios.domain.model.Usuario;
import com.plazoleta.usuarios.domain.spi.ClaveEncoderPort;
import com.plazoleta.usuarios.domain.spi.RolPersistencePort;
import com.plazoleta.usuarios.domain.spi.UsuarioPersistencePort;

public class UsuarioUseCase implements UsuarioServicePort {

    private final UsuarioPersistencePort usuarioPersistencePort;
    private final RolPersistencePort rolPersistencePort;
    private final ClaveEncoderPort claveEncoderPort;

    public UsuarioUseCase(UsuarioPersistencePort usuarioPersistencePort, RolPersistencePort rolPersistencePort,
                          ClaveEncoderPort claveEncoderPort) {
        this.usuarioPersistencePort = usuarioPersistencePort;
        this.rolPersistencePort = rolPersistencePort;
        this.claveEncoderPort = claveEncoderPort;
    }

    @Override
    public Usuario crearPropietario(Usuario usuario) {
        if (usuario.getFechaNacimiento() == null) {
            throw new DatosInvalidosException("La fecha de nacimiento es obligatoria");
        }
        if (!usuario.esMayorDeEdad()) {
            throw new DatosInvalidosException("El propietario debe ser mayor de edad");
        }
        return crearConRol(usuario, NombreRol.PROPIETARIO);
    }

    @Override
    public Usuario crearEmpleado(Usuario usuario) {
        return crearConRol(usuario, NombreRol.EMPLEADO);
    }

    @Override
    public Usuario crearCliente(Usuario usuario) {
        return crearConRol(usuario, NombreRol.CLIENTE);
    }

    @Override
    public Usuario obtenerPorId(Long id) {
        return usuarioPersistencePort.buscarPorId(id).orElseThrow(() -> new UsuarioNoEncontradoException(id));
    }

    private Usuario crearConRol(Usuario usuario, NombreRol nombreRol) {
        if (usuarioPersistencePort.existePorCorreo(usuario.getCorreo())) {
            throw new UsuarioDuplicadoException("Ya existe un usuario con el correo " + usuario.getCorreo());
        }
        if (usuarioPersistencePort.existePorDocumento(usuario.getDocumento())) {
            throw new UsuarioDuplicadoException("Ya existe un usuario con el documento " + usuario.getDocumento());
        }
        Rol rol = rolPersistencePort.buscarPorNombre(nombreRol)
                .orElseThrow(() -> new RolNoEncontradoException(nombreRol));
        usuario.asignarRol(rol);
        usuario.asignarClave(claveEncoderPort.cifrar(usuario.getClave()));
        return usuarioPersistencePort.guardar(usuario);
    }
}
