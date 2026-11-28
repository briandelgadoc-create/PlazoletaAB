package com.plazoleta.plazoleta.infrastructure.input.rest;

import com.plazoleta.plazoleta.application.dto.EmpleadoRequest;
import com.plazoleta.plazoleta.application.dto.EmpleadoResponse;
import com.plazoleta.plazoleta.application.dto.PaginaResponse;
import com.plazoleta.plazoleta.application.dto.PlatoResponse;
import com.plazoleta.plazoleta.application.dto.RestauranteRequest;
import com.plazoleta.plazoleta.application.dto.RestauranteResponse;
import com.plazoleta.plazoleta.application.dto.RestauranteResumenResponse;
import com.plazoleta.plazoleta.application.handler.PlatoHandler;
import com.plazoleta.plazoleta.application.handler.RestauranteHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/restaurantes")
@Tag(name = "Restaurantes")
public class RestauranteController {

    private final RestauranteHandler restauranteHandler;
    private final PlatoHandler platoHandler;

    public RestauranteController(RestauranteHandler restauranteHandler, PlatoHandler platoHandler) {
        this.restauranteHandler = restauranteHandler;
        this.platoHandler = platoHandler;
    }

    @PostMapping
    @Operation(summary = "Crear restaurante (HU 2) - solo ADMINISTRADOR")
    public ResponseEntity<RestauranteResponse> crear(@RequestBody RestauranteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restauranteHandler.crear(request));
    }

    @GetMapping
    @Operation(summary = "Listar restaurantes por orden alfabético, paginado (HU 9) - solo CLIENTE")
    public PaginaResponse<RestauranteResumenResponse> listar(@RequestParam(defaultValue = "0") int pagina,
                                                             @RequestParam(defaultValue = "10") int tamanio) {
        return restauranteHandler.listar(pagina, tamanio);
    }

    @GetMapping("/{idRestaurante}/platos")
    @Operation(summary = "Listar el menú de un restaurante, paginado y filtrable por categoría (HU 10) - solo CLIENTE")
    public PaginaResponse<PlatoResponse> listarPlatos(@PathVariable Long idRestaurante,
                                                      @RequestParam(required = false) Long idCategoria,
                                                      @RequestParam(defaultValue = "0") int pagina,
                                                      @RequestParam(defaultValue = "10") int tamanio) {
        return platoHandler.listarPorRestaurante(idRestaurante, idCategoria, pagina, tamanio);
    }

    @PostMapping("/{idRestaurante}/empleados")
    @Operation(summary = "Crear la cuenta de un empleado y asociarlo al restaurante (HU 6) - solo PROPIETARIO")
    public ResponseEntity<EmpleadoResponse> crearEmpleado(@PathVariable Long idRestaurante,
                                                          @RequestBody EmpleadoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restauranteHandler.crearEmpleado(idRestaurante, request));
    }
}
