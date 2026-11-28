package com.plazoleta.mensajeria.infrastructure.configuration;

import com.plazoleta.mensajeria.domain.api.MensajeServicePort;
import com.plazoleta.mensajeria.domain.spi.SmsSenderPort;
import com.plazoleta.mensajeria.domain.usecase.MensajeUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public MensajeServicePort mensajeServicePort(SmsSenderPort smsSenderPort) {
        return new MensajeUseCase(smsSenderPort);
    }
}
