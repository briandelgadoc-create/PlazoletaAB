package com.plazoleta.trazabilidad.infrastructure.output.mongo.adapter;

import com.plazoleta.trazabilidad.domain.model.LogPedido;
import com.plazoleta.trazabilidad.domain.spi.ILogPersistencePort;
import com.plazoleta.trazabilidad.infrastructure.output.mongo.mapper.LogDocumentMapper;
import com.plazoleta.trazabilidad.infrastructure.output.mongo.repository.ILogPedidoRepository;

import java.util.List;

public class LogMongoAdapter implements ILogPersistencePort {

    private final ILogPedidoRepository repository;
    private final LogDocumentMapper mapper;

    public LogMongoAdapter(ILogPedidoRepository repository, LogDocumentMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public LogPedido guardar(LogPedido log) {
        return mapper.toModel(repository.save(mapper.toDocument(log)));
    }

    @Override
    public List<LogPedido> buscarPorPedido(Long idPedido) {
        return repository.findByIdPedidoOrderByFechaAsc(idPedido).stream().map(mapper::toModel).toList();
    }

    @Override
    public List<LogPedido> buscarPorRestaurante(Long idRestaurante) {
        return repository.findByIdRestauranteOrderByFechaAsc(idRestaurante).stream().map(mapper::toModel).toList();
    }
}
