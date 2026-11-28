package com.plazoleta.mensajeria.infrastructure.exception;

public record ErrorResponse(int status, String error, String mensaje) {}
