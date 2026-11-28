package com.plazoleta.trazabilidad.application.handler;

import com.plazoleta.trazabilidad.application.dto.EficienciaResponseDto;
import com.plazoleta.trazabilidad.application.dto.LogRequestDto;
import com.plazoleta.trazabilidad.application.dto.LogResponseDto;

import java.util.List;

public interface ITrazabilidadHandler {

    LogResponseDto registrarCambioEstado(LogRequestDto request);

    List<LogResponseDto> consultarTrazabilidadPedido(Long idPedido, Long idCliente);

    EficienciaResponseDto consultarEficiencia(Long idRestaurante, Long idPropietario);
}
