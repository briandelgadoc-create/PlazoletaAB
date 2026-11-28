package com.plazoleta.plazoleta.infrastructure.input.rest;

import com.plazoleta.plazoleta.application.dto.CategoriaResponse;
import com.plazoleta.plazoleta.application.dto.PlatoActualizarRequest;
import com.plazoleta.plazoleta.application.dto.PlatoEstadoRequest;
import com.plazoleta.plazoleta.application.dto.PlatoRequest;
import com.plazoleta.plazoleta.application.dto.PlatoResponse;
import com.plazoleta.plazoleta.application.handler.PlatoHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Platos")
public class PlatoController {

    private final PlatoHandler handler;

    public PlatoController(PlatoHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/platos")
    @Operation(summary = "Crear plato (HU 3) - solo PROPIETARIO del restaurante")
    public ResponseEntity<PlatoResponse> crear(@RequestBody PlatoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(handler.crear(request));
    }

    @PutMapping("/platos/{idPlato}")
    @Operation(summary = "Modificar precio y descripción de un plato (HU 4) - solo PROPIETARIO del restaurante")
    public PlatoResponse actualizar(@PathVariable Long idPlato, @RequestBody PlatoActualizarRequest request) {
        return handler.actualizar(idPlato, request);
    }

    @PatchMapping("/platos/{idPlato}/estado")
    @Operation(summary = "Habilitar o deshabilitar un plato (HU 7) - solo PROPIETARIO del restaurante")
    public PlatoResponse cambiarEstado(@PathVariable Long idPlato, @RequestBody PlatoEstadoRequest request) {
        return handler.cambiarEstado(idPlato, request);
    }

    @GetMapping("/categorias")
    @Operation(summary = "Listar las categorías de platos (para conocer su id al crear platos)")
    public List<CategoriaResponse> listarCategorias() {
        return handler.listarCategorias();
    }
}
