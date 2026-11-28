package com.plazoleta.usuarios.infrastructure.configuration;

import com.plazoleta.usuarios.domain.api.AutenticacionServicePort;
import com.plazoleta.usuarios.domain.api.UsuarioServicePort;
import com.plazoleta.usuarios.domain.spi.ClaveEncoderPort;
import com.plazoleta.usuarios.domain.spi.RolPersistencePort;
import com.plazoleta.usuarios.domain.spi.TokenPort;
import com.plazoleta.usuarios.domain.spi.UsuarioPersistencePort;
import com.plazoleta.usuarios.domain.usecase.AutenticacionUseCase;
import com.plazoleta.usuarios.domain.usecase.UsuarioUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Aquí Spring conecta los casos de uso (dominio puro) con sus puertos de salida. */
@Configuration
public class BeanConfiguration {

    @Bean
    public UsuarioServicePort usuarioServicePort(UsuarioPersistencePort usuarioPersistencePort,
                                                 RolPersistencePort rolPersistencePort,
                                                 ClaveEncoderPort claveEncoderPort) {
        return new UsuarioUseCase(usuarioPersistencePort, rolPersistencePort, claveEncoderPort);
    }

    @Bean
    public AutenticacionServicePort autenticacionServicePort(UsuarioPersistencePort usuarioPersistencePort,
                                                             ClaveEncoderPort claveEncoderPort,
                                                             TokenPort tokenPort) {
        return new AutenticacionUseCase(usuarioPersistencePort, claveEncoderPort, tokenPort);
    }
}
