package com.plazoleta.trazabilidad.application.handler;

import com.plazoleta.trazabilidad.domain.model.LogPedido;
import java.util.ArrayList;
import com.plazoleta.trazabilidad.application.dto.EficienciaResponseDto;
import com.plazoleta.trazabilidad.application.dto.LogRequestDto;
import com.plazoleta.trazabilidad.application.dto.LogResponseDto;
import com.plazoleta.trazabilidad.application.mapper.LogDtoMapper;
import com.plazoleta.trazabilidad.domain.api.ITrazabilidadServicePort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrazabilidadHandler implements ITrazabilidadHandler {

    private final ITrazabilidadServicePort servicePort;
    private final LogDtoMapper mapper;

    public TrazabilidadHandler(ITrazabilidadServicePort servicePort, LogDtoMapper mapper) {
        this.servicePort = servicePort;
        this.mapper = mapper;
    }

    @Override
    public LogResponseDto registrarCambioEstado(LogRequestDto request) {
        return mapper.toResponse(servicePort.registrarCambioEstado(mapper.toModel(request)));
    }

    @Override
    public List<LogResponseDto> consultarTrazabilidadPedido(Long idPedido, Long idCliente) {
        List<LogPedido> logs = servicePort.consultarTrazabilidadPedido(idPedido, idCliente);
        List<LogResponseDto> respuesta = new ArrayList<>();
        for (int i = 0; i < logs.size(); i++) {
            respuesta.add(mapper.toResponse(logs.get(i), i == 0 ? null : logs.get(i - 1)));
        }
        return respuesta;
    }

    @Override
    public EficienciaResponseDto consultarEficiencia(Long idRestaurante, Long idPropietario) {
        return mapper.toResponse(servicePort.consultarEficiencia(idRestaurante, idPropietario));
    }
}
