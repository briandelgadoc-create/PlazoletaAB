package com.plazoleta.usuarios.infrastructure.exception;

public record ErrorResponse(int status, String error, String mensaje) {}
