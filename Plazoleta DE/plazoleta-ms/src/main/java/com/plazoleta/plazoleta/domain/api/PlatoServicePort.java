package com.plazoleta.plazoleta.domain.api;

import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Plato;

public interface PlatoServicePort {
    Plato crear(Plato plato);
    Plato actualizar(Long idPlato, Integer precio, String descripcion);
    Plato cambiarEstado(Long idPlato, boolean activo);
    PageResult<Plato> listarPorRestaurante(Long idRestaurante, Long idCategoria, int pagina, int tamanio);
}
