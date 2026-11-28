package com.plazoleta.plazoleta.domain.api;

import com.plazoleta.plazoleta.domain.model.Categoria;

import java.util.List;

public interface CategoriaServicePort {
    List<Categoria> listar();
}
