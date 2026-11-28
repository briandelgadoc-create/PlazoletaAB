package com.plazoleta.plazoleta.application.dto;

public record PlatoResponse(
        Long id,
        String nombre,
        Integer precio,
        String descripcion,
        String urlImagen,
        Long idCategoria,
        Long idRestaurante,
        boolean activo) {}
