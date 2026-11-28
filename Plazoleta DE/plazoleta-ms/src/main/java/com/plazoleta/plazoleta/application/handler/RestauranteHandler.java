package com.plazoleta.plazoleta.application.handler;

import com.plazoleta.plazoleta.application.dto.EmpleadoRequest;
import com.plazoleta.plazoleta.application.dto.EmpleadoResponse;
import com.plazoleta.plazoleta.application.dto.PaginaResponse;
import com.plazoleta.plazoleta.application.dto.RestauranteRequest;
import com.plazoleta.plazoleta.application.dto.RestauranteResponse;
import com.plazoleta.plazoleta.application.dto.RestauranteResumenResponse;
import com.plazoleta.plazoleta.application.mapper.RestauranteDtoMapper;
import com.plazoleta.plazoleta.domain.api.EmpleadoServicePort;
import com.plazoleta.plazoleta.domain.api.RestauranteServicePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RestauranteHandler {

    private final RestauranteServicePort restauranteServicePort;
    private final EmpleadoServicePort empleadoServicePort;
    private final RestauranteDtoMapper mapper;

    public RestauranteHandler(RestauranteServicePort restauranteServicePort, EmpleadoServicePort empleadoServicePort,
                              RestauranteDtoMapper mapper) {
        this.restauranteServicePort = restauranteServicePort;
        this.empleadoServicePort = empleadoServicePort;
        this.mapper = mapper;
    }

    public RestauranteResponse crear(RestauranteRequest request) {
        return mapper.toResponse(restauranteServicePort.crear(mapper.toDomain(request)));
    }

    @Transactional(readOnly = true)
    public PaginaResponse<RestauranteResumenResponse> listar(int pagina, int tamanio) {
        return PaginaResponse.de(restauranteServicePort.listar(pagina, tamanio), mapper::toResumen);
    }

    public EmpleadoResponse crearEmpleado(Long idRestaurante, EmpleadoRequest request) {
        Long idEmpleado = empleadoServicePort.crearEmpleado(idRestaurante, mapper.toDatosEmpleado(request));
        return new EmpleadoResponse(idEmpleado, idRestaurante, request.nombre(), request.apellido(), request.correo());
    }
}
