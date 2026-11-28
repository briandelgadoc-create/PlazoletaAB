package com.plazoleta.trazabilidad.infrastructure.output.mongo.mapper;

import com.plazoleta.trazabilidad.domain.model.EstadoPedido;
import com.plazoleta.trazabilidad.domain.model.LogPedido;
import com.plazoleta.trazabilidad.infrastructure.output.mongo.document.LogPedidoDocument;
import org.springframework.stereotype.Component;

@Component
public class LogDocumentMapper {

    public LogPedidoDocument toDocument(LogPedido l) {
        LogPedidoDocument d = new LogPedidoDocument();
        d.setId(l.getId());
        d.setIdPedido(l.getIdPedido());
        d.setIdCliente(l.getIdCliente());
        d.setIdRestaurante(l.getIdRestaurante());
        d.setIdPropietario(l.getIdPropietario());
        d.setIdEmpleado(l.getIdEmpleado());
        d.setEstadoAnterior(l.getEstadoAnterior() != null ? l.getEstadoAnterior().name() : null);
        d.setEstadoNuevo(l.getEstadoNuevo() != null ? l.getEstadoNuevo().name() : null);
        d.setFecha(l.getFecha());
        return d;
    }

    public LogPedido toModel(LogPedidoDocument d) {
        LogPedido l = new LogPedido(d.getId(), d.getIdPedido(), d.getIdCliente(), d.getIdRestaurante(),
                d.getIdEmpleado(),
                d.getEstadoAnterior() != null ? EstadoPedido.valueOf(d.getEstadoAnterior()) : null,
                d.getEstadoNuevo() != null ? EstadoPedido.valueOf(d.getEstadoNuevo()) : null,
                d.getFecha());
        l.setIdPropietario(d.getIdPropietario());
        return l;
    }
}
