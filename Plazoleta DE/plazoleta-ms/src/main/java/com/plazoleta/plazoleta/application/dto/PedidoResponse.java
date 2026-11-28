package com.plazoleta.plazoleta.application.dto;

import java.time.LocalDateTime;
import java.util.List;

/** El PIN no se incluye a propósito: solo el cliente lo recibe por SMS. */
public record PedidoResponse(
        Long id,
        Long idCliente,
        Long idRestaurante,
        LocalDateTime fecha,
        String estado,
        Long idChef,
        List<PedidoPlatoResponse> platos) {}
