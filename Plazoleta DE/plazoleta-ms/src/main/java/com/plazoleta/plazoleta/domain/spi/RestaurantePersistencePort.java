package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurante;

import java.util.Optional;

public interface RestaurantePersistencePort {
    Restaurante guardar(Restaurante restaurante);
    Optional<Restaurante> buscarPorId(Long id);
    boolean existePorNit(String nit);
    /** Ordenados alfabéticamente por nombre. */
    PageResult<Restaurante> listar(int pagina, int tamanio);
}
