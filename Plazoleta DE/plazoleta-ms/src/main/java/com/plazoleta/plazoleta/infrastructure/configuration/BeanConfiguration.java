package com.plazoleta.plazoleta.infrastructure.configuration;

import com.plazoleta.plazoleta.domain.api.CategoriaServicePort;
import com.plazoleta.plazoleta.domain.api.EmpleadoServicePort;
import com.plazoleta.plazoleta.domain.api.PedidoServicePort;
import com.plazoleta.plazoleta.domain.api.PlatoServicePort;
import com.plazoleta.plazoleta.domain.api.RestauranteServicePort;
import com.plazoleta.plazoleta.domain.spi.CategoriaPersistencePort;
import com.plazoleta.plazoleta.domain.spi.EmpleadoRestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.MensajeriaClientPort;
import com.plazoleta.plazoleta.domain.spi.PedidoPersistencePort;
import com.plazoleta.plazoleta.domain.spi.PinGeneratorPort;
import com.plazoleta.plazoleta.domain.spi.PlatoPersistencePort;
import com.plazoleta.plazoleta.domain.spi.RestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.TrazabilidadClientPort;
import com.plazoleta.plazoleta.domain.spi.UsuarioAutenticadoPort;
import com.plazoleta.plazoleta.domain.spi.UsuarioClientPort;
import com.plazoleta.plazoleta.domain.usecase.CategoriaUseCase;
import com.plazoleta.plazoleta.domain.usecase.EmpleadoUseCase;
import com.plazoleta.plazoleta.domain.usecase.PedidoUseCase;
import com.plazoleta.plazoleta.domain.usecase.PlatoUseCase;
import com.plazoleta.plazoleta.domain.usecase.RestauranteUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Aquí Spring conecta los casos de uso (dominio puro) con sus puertos de salida. */
@Configuration
public class BeanConfiguration {

    @Bean
    public RestauranteServicePort restauranteServicePort(RestaurantePersistencePort restaurantePersistence,
                                                         UsuarioClientPort usuarioClient) {
        return new RestauranteUseCase(restaurantePersistence, usuarioClient);
    }

    @Bean
    public EmpleadoServicePort empleadoServicePort(RestaurantePersistencePort restaurantePersistence,
                                                   EmpleadoRestaurantePersistencePort empleadoRestaurantePersistence,
                                                   UsuarioClientPort usuarioClient,
                                                   UsuarioAutenticadoPort usuarioAutenticado) {
        return new EmpleadoUseCase(restaurantePersistence, empleadoRestaurantePersistence, usuarioClient,
                usuarioAutenticado);
    }

    @Bean
    public PlatoServicePort platoServicePort(PlatoPersistencePort platoPersistence,
                                             RestaurantePersistencePort restaurantePersistence,
                                             CategoriaPersistencePort categoriaPersistence,
                                             UsuarioAutenticadoPort usuarioAutenticado) {
        return new PlatoUseCase(platoPersistence, restaurantePersistence, categoriaPersistence, usuarioAutenticado);
    }

    @Bean
    public CategoriaServicePort categoriaServicePort(CategoriaPersistencePort categoriaPersistence) {
        return new CategoriaUseCase(categoriaPersistence);
    }

    @Bean
    public PedidoServicePort pedidoServicePort(PedidoPersistencePort pedidoPersistence,
                                               RestaurantePersistencePort restaurantePersistence,
                                               PlatoPersistencePort platoPersistence,
                                               EmpleadoRestaurantePersistencePort empleadoRestaurantePersistence,
                                               UsuarioClientPort usuarioClient,
                                               MensajeriaClientPort mensajeriaClient,
                                               UsuarioAutenticadoPort usuarioAutenticado,
                                               PinGeneratorPort pinGenerator,
                                               TrazabilidadClientPort trazabilidadClient) {
        return new PedidoUseCase(pedidoPersistence, restaurantePersistence, platoPersistence,
                empleadoRestaurantePersistence, usuarioClient, mensajeriaClient, usuarioAutenticado, pinGenerator,
                trazabilidadClient);
    }
}
