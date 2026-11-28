package com.plazoleta.plazoleta.domain.spi;

import java.util.Optional;

public interface EmpleadoRestaurantePersistencePort {
    void guardar(Long idRestaurante, Long idEmpleado);
    Optional<Long> buscarIdRestaurantePorEmpleado(Long idEmpleado);
}
