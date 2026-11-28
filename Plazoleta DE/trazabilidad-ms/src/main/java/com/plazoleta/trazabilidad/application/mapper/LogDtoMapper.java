package com.plazoleta.trazabilidad.application.mapper;

import java.time.Duration;
import com.plazoleta.trazabilidad.application.dto.EficienciaResponseDto;
import com.plazoleta.trazabilidad.application.dto.LogRequestDto;
import com.plazoleta.trazabilidad.application.dto.LogResponseDto;
import com.plazoleta.trazabilidad.domain.exception.DomainException;
import com.plazoleta.trazabilidad.domain.model.EficienciaRestaurante;
import com.plazoleta.trazabilidad.domain.model.EstadoPedido;
import com.plazoleta.trazabilidad.domain.model.LogPedido;
import org.springframework.stereotype.Component;

@Component
public class LogDtoMapper {

    public LogPedido toModel(LogRequestDto dto) {
        LogPedido log = new LogPedido();
        log.setIdPedido(dto.idPedido());
        log.setIdCliente(dto.idCliente());
        log.setIdRestaurante(dto.idRestaurante());
        log.setIdPropietario(dto.idPropietario());
        log.setIdEmpleado(dto.idEmpleado());
        log.setEstadoAnterior(parseEstado(dto.estadoAnterior()));
        log.setEstadoNuevo(parseEstado(dto.estadoNuevo()));
        return log;
    }

    public LogResponseDto toResponse(LogPedido l) {
        return toResponse(l, null);
    }

    /** previo = registro anterior del mismo pedido: sirve para saber cuánto duró el pedido en el estado anterior. */
    public LogResponseDto toResponse(LogPedido l, LogPedido previo) {
        Long segundos = (previo != null && previo.getFecha() != null && l.getFecha() != null)
                ? Duration.between(previo.getFecha(), l.getFecha()).getSeconds() : null;
        return new LogResponseDto(l.getId(), l.getIdPedido(), l.getIdCliente(), l.getIdRestaurante(),
                l.getIdEmpleado(),
                l.getEstadoAnterior() != null ? l.getEstadoAnterior().name() : null,
                l.getEstadoNuevo() != null ? l.getEstadoNuevo().name() : null,
                l.getFecha(), segundos);
    }

    public EficienciaResponseDto toResponse(EficienciaRestaurante e) {
        return new EficienciaResponseDto(
                e.pedidos().stream()
                        .map(t -> new EficienciaResponseDto.TiempoPedidoDto(t.idPedido(), t.idEmpleado(), t.tiempoSegundos()))
                        .toList(),
                e.rankingEmpleados().stream()
                        .map(r -> new EficienciaResponseDto.RankingEmpleadoDto(r.idEmpleado(), r.tiempoMedioSegundos(), r.pedidosEntregados()))
                        .toList());
    }

    private EstadoPedido parseEstado(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return EstadoPedido.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DomainException("Estado inválido: " + valor
                    + ". Valores permitidos: PENDIENTE, EN_PREPARACION, LISTO, ENTREGADO, CANCELADO");
        }
    }
}
