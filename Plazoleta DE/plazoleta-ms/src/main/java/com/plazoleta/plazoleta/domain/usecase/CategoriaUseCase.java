package com.plazoleta.plazoleta.domain.usecase;

import com.plazoleta.plazoleta.domain.api.CategoriaServicePort;
import com.plazoleta.plazoleta.domain.model.Categoria;
import com.plazoleta.plazoleta.domain.spi.CategoriaPersistencePort;

import java.util.List;

public class CategoriaUseCase implements CategoriaServicePort {

    private final CategoriaPersistencePort categoriaPersistence;

    public CategoriaUseCase(CategoriaPersistencePort categoriaPersistence) {
        this.categoriaPersistence = categoriaPersistence;
    }

    @Override
    public List<Categoria> listar() {
        return categoriaPersistence.listar();
    }
}
