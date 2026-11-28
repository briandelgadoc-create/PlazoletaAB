package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Plato;

import java.util.Optional;

public interface PlatoPersistencePort {
    Plato guardar(Plato plato);
    Optional<Plato> buscarPorId(Long id);
    /** idCategoria puede ser null para no filtrar. Solo devuelve platos activos. */
    PageResult<Plato> listarActivosPorRestaurante(Long idRestaurante, Long idCategoria, int pagina, int tamanio);
}
