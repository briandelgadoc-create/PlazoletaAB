package com.plazoleta.plazoleta.application.mapper;

import com.plazoleta.plazoleta.application.dto.CategoriaResponse;
import com.plazoleta.plazoleta.application.dto.PlatoRequest;
import com.plazoleta.plazoleta.application.dto.PlatoResponse;
import com.plazoleta.plazoleta.domain.model.Categoria;
import com.plazoleta.plazoleta.domain.model.Plato;
import org.springframework.stereotype.Component;

@Component
public class PlatoDtoMapper {

    public Plato toDomain(PlatoRequest r) {
        return new Plato(null, r.nombre(), r.precio(), r.descripcion(), r.urlImagen(), r.idCategoria(),
                r.idRestaurante(), true);
    }

    public PlatoResponse toResponse(Plato p) {
        return new PlatoResponse(p.getId(), p.getNombre(), p.getPrecio(), p.getDescripcion(), p.getUrlImagen(),
                p.getIdCategoria(), p.getIdRestaurante(), p.isActivo());
    }

    public CategoriaResponse toResponse(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion());
    }
}
