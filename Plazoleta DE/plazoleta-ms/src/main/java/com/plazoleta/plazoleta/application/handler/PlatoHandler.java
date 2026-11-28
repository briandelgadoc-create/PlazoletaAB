package com.plazoleta.plazoleta.application.handler;

import com.plazoleta.plazoleta.application.dto.CategoriaResponse;
import com.plazoleta.plazoleta.application.dto.PaginaResponse;
import com.plazoleta.plazoleta.application.dto.PlatoActualizarRequest;
import com.plazoleta.plazoleta.application.dto.PlatoEstadoRequest;
import com.plazoleta.plazoleta.application.dto.PlatoRequest;
import com.plazoleta.plazoleta.application.dto.PlatoResponse;
import com.plazoleta.plazoleta.application.mapper.PlatoDtoMapper;
import com.plazoleta.plazoleta.domain.api.CategoriaServicePort;
import com.plazoleta.plazoleta.domain.api.PlatoServicePort;
import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PlatoHandler {

    private final PlatoServicePort platoServicePort;
    private final CategoriaServicePort categoriaServicePort;
    private final PlatoDtoMapper mapper;

    public PlatoHandler(PlatoServicePort platoServicePort, CategoriaServicePort categoriaServicePort,
                        PlatoDtoMapper mapper) {
        this.platoServicePort = platoServicePort;
        this.categoriaServicePort = categoriaServicePort;
        this.mapper = mapper;
    }

    public PlatoResponse crear(PlatoRequest request) {
        return mapper.toResponse(platoServicePort.crear(mapper.toDomain(request)));
    }

    public PlatoResponse actualizar(Long idPlato, PlatoActualizarRequest request) {
        return mapper.toResponse(platoServicePort.actualizar(idPlato, request.precio(), request.descripcion()));
    }

    public PlatoResponse cambiarEstado(Long idPlato, PlatoEstadoRequest request) {
        if (request.activo() == null) {
            throw new DatosInvalidosException("Debes indicar si el plato está activo (true) o inactivo (false)");
        }
        return mapper.toResponse(platoServicePort.cambiarEstado(idPlato, request.activo()));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<PlatoResponse> listarPorRestaurante(Long idRestaurante, Long idCategoria, int pagina,
                                                              int tamanio) {
        return PaginaResponse.de(platoServicePort.listarPorRestaurante(idRestaurante, idCategoria, pagina, tamanio),
                mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarCategorias() {
        return categoriaServicePort.listar().stream().map(mapper::toResponse).toList();
    }
}
