package com.plazoleta.usuarios.application.handler;

import com.plazoleta.usuarios.application.dto.LoginRequest;
import com.plazoleta.usuarios.application.dto.TokenResponse;
import com.plazoleta.usuarios.domain.api.AutenticacionServicePort;
import org.springframework.stereotype.Service;

@Service
public class AutenticacionHandler {

    private final AutenticacionServicePort autenticacionServicePort;

    public AutenticacionHandler(AutenticacionServicePort autenticacionServicePort) {
        this.autenticacionServicePort = autenticacionServicePort;
    }

    public TokenResponse login(LoginRequest request) {
        return new TokenResponse(autenticacionServicePort.login(request.correo(), request.clave()));
    }
}
