package com.plazoleta.plazoleta.application.dto;

public record EmpleadoRequest(
        String nombre,
        String apellido,
        String documento,
        String celular,
        String correo,
        String clave) {}
