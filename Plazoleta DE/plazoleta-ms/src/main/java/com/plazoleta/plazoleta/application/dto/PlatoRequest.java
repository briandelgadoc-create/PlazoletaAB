package com.plazoleta.plazoleta.application.dto;

public record PlatoRequest(
        String nombre,
        Integer precio,
        String descripcion,
        String urlImagen,
        Long idCategoria,
        Long idRestaurante) {}
