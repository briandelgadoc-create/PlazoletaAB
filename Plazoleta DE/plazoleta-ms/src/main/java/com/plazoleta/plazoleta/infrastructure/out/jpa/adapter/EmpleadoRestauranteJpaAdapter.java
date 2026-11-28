package com.plazoleta.plazoleta.infrastructure.out.jpa.adapter;

import com.plazoleta.plazoleta.domain.spi.EmpleadoRestaurantePersistencePort;
import com.plazoleta.plazoleta.infrastructure.out.jpa.entity.RestauranteEmpleadoEntity;
import com.plazoleta.plazoleta.infrastructure.out.jpa.repository.RestauranteEmpleadoRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class EmpleadoRestauranteJpaAdapter implements EmpleadoRestaurantePersistencePort {

    private final RestauranteEmpleadoRepository repository;

    public EmpleadoRestauranteJpaAdapter(RestauranteEmpleadoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void guardar(Long idRestaurante, Long idEmpleado) {
        RestauranteEmpleadoEntity entity = new RestauranteEmpleadoEntity();
        entity.setIdRestaurante(idRestaurante);
        entity.setIdEmpleado(idEmpleado);
        repository.save(entity);
    }

    @Override
    public Optional<Long> buscarIdRestaurantePorEmpleado(Long idEmpleado) {
        return repository.findByIdEmpleado(idEmpleado).map(RestauranteEmpleadoEntity::getIdRestaurante);
    }
}
