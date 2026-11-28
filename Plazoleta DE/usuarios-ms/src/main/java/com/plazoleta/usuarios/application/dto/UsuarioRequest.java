package com.plazoleta.usuarios.application.dto;

import java.time.LocalDate;

public record UsuarioRequest(
        String nombre,
        String apellido,
        String documento,
        String celular,
        LocalDate fechaNacimiento,
        String correo,
        String clave) {}
