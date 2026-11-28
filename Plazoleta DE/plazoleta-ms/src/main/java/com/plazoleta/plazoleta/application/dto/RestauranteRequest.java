package com.plazoleta.plazoleta.application.dto;

public record RestauranteRequest(
        String nombre,
        String nit,
        String direccion,
        String telefono,
        String urlLogo,
        Long idPropietario) {}
