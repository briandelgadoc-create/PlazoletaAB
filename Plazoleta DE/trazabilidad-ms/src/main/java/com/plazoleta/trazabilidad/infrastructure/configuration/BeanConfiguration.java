package com.plazoleta.trazabilidad.infrastructure.configuration;

import com.plazoleta.trazabilidad.domain.api.ITrazabilidadServicePort;
import com.plazoleta.trazabilidad.domain.spi.ILogPersistencePort;
import com.plazoleta.trazabilidad.domain.usecase.TrazabilidadUseCase;
import com.plazoleta.trazabilidad.infrastructure.output.mongo.adapter.LogMongoAdapter;
import com.plazoleta.trazabilidad.infrastructure.output.mongo.mapper.LogDocumentMapper;
import com.plazoleta.trazabilidad.infrastructure.output.mongo.repository.ILogPedidoRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Conecta puertos con adaptadores. El dominio no conoce Spring. */
@Configuration
public class BeanConfiguration {

    @Bean
    public ILogPersistencePort logPersistencePort(ILogPedidoRepository repository, LogDocumentMapper mapper) {
        return new LogMongoAdapter(repository, mapper);
    }

    @Bean
    public ITrazabilidadServicePort trazabilidadServicePort(ILogPersistencePort persistencePort) {
        return new TrazabilidadUseCase(persistencePort);
    }
}
