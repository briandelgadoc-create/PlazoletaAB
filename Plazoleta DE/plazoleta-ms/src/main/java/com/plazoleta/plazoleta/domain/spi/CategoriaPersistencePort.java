package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.Categoria;

import java.util.List;
import java.util.Optional;

public interface CategoriaPersistencePort {
    Optional<Categoria> buscarPorId(Long id);
    List<Categoria> listar();
}
