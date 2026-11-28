package com.plazoleta.plazoleta.application.dto;

import java.util.List;

public record PedidoRequest(Long idRestaurante, List<PedidoPlatoRequest> platos) {}
