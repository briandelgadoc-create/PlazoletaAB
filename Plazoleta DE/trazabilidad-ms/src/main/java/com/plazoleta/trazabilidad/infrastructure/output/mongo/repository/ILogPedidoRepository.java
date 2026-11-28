package com.plazoleta.trazabilidad.infrastructure.output.mongo.repository;

import com.plazoleta.trazabilidad.infrastructure.output.mongo.document.LogPedidoDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ILogPedidoRepository extends MongoRepository<LogPedidoDocument, String> {

    List<LogPedidoDocument> findByIdPedidoOrderByFechaAsc(Long idPedido);

    List<LogPedidoDocument> findByIdRestauranteOrderByFechaAsc(Long idRestaurante);
}
