package com.plazoleta.usuarios.infrastructure.input.rest;

import com.plazoleta.usuarios.application.dto.LoginRequest;
import com.plazoleta.usuarios.application.dto.TokenResponse;
import com.plazoleta.usuarios.application.handler.AutenticacionHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación")
public class AuthController {

    private final AutenticacionHandler handler;

    public AuthController(AutenticacionHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión con correo y clave (HU 5)")
    public TokenResponse login(@RequestBody LoginRequest request) {
        return handler.login(request);
    }
}
