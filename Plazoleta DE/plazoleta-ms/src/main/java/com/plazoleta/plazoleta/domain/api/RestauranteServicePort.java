package com.plazoleta.plazoleta.domain.api;

import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurante;

public interface RestauranteServicePort {
    Restaurante crear(Restaurante restaurante);
    PageResult<Restaurante> listar(int pagina, int tamanio);
}
