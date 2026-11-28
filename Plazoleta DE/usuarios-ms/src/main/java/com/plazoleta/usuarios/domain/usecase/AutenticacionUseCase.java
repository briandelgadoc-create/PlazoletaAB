package com.plazoleta.usuarios.domain.usecase;

import com.plazoleta.usuarios.domain.api.AutenticacionServicePort;
import com.plazoleta.usuarios.domain.exception.CredencialesInvalidasException;
import com.plazoleta.usuarios.domain.model.Usuario;
import com.plazoleta.usuarios.domain.spi.ClaveEncoderPort;
import com.plazoleta.usuarios.domain.spi.TokenPort;
import com.plazoleta.usuarios.domain.spi.UsuarioPersistencePort;

public class AutenticacionUseCase implements AutenticacionServicePort {

    private final UsuarioPersistencePort usuarioPersistencePort;
    private final ClaveEncoderPort claveEncoderPort;
    private final TokenPort tokenPort;

    public AutenticacionUseCase(UsuarioPersistencePort usuarioPersistencePort, ClaveEncoderPort claveEncoderPort,
                                TokenPort tokenPort) {
        this.usuarioPersistencePort = usuarioPersistencePort;
        this.claveEncoderPort = claveEncoderPort;
        this.tokenPort = tokenPort;
    }

    @Override
    public String login(String correo, String clave) {
        if (correo == null || clave == null) throw new CredencialesInvalidasException();
        Usuario usuario = usuarioPersistencePort.buscarPorCorreo(correo)
                .orElseThrow(CredencialesInvalidasException::new);
        if (!claveEncoderPort.coincide(clave, usuario.getClave())) {
            throw new CredencialesInvalidasException();
        }
        return tokenPort.generar(usuario);
    }
}
