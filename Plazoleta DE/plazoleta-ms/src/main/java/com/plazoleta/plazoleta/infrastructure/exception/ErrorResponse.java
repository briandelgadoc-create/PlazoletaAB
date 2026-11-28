package com.plazoleta.plazoleta.infrastructure.exception;

public record ErrorResponse(int status, String error, String mensaje) {}
