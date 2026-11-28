package com.plazoleta.trazabilidad.infrastructure.input.rest;

import com.plazoleta.trazabilidad.application.dto.EficienciaResponseDto;
import com.plazoleta.trazabilidad.application.dto.LogRequestDto;
import com.plazoleta.trazabilidad.application.dto.LogResponseDto;
import com.plazoleta.trazabilidad.application.handler.ITrazabilidadHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/trazabilidad")
@Tag(name = "Trazabilidad")
public class TrazabilidadRestController {

    private final ITrazabilidadHandler handler;

    public TrazabilidadRestController(ITrazabilidadHandler handler) {
        this.handler = handler;
    }

    @Operation(summary = "HU17 - Registrar un cambio de estado de un pedido (lo llama el microservicio Plazoleta)")
    @ApiResponse(responseCode = "201", description = "Registro creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @PostMapping
    public ResponseEntity<LogResponseDto> registrar(@RequestBody LogRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(handler.registrarCambioEstado(request));
    }

    @Operation(summary = "HU17 - El cliente consulta la trazabilidad de su pedido (el cliente sale del token JWT)")
    @ApiResponse(responseCode = "200", description = "Historial del pedido")
    @ApiResponse(responseCode = "403", description = "El pedido no es del cliente")
    @ApiResponse(responseCode = "404", description = "El pedido no tiene registros")
    @GetMapping("/pedidos/{idPedido}")
    public ResponseEntity<List<LogResponseDto>> consultarPedido(@PathVariable Long idPedido,
                                                                Authentication authentication) {
        Long idCliente = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(handler.consultarTrazabilidadPedido(idPedido, idCliente));
    }

    @Operation(summary = "HU18 - Eficiencia de los pedidos de un restaurante (tiempo por pedido y ranking de empleados)")
    @ApiResponse(responseCode = "200", description = "Tiempos y ranking")
    @ApiResponse(responseCode = "403", description = "El restaurante no es del propietario")
    @GetMapping("/restaurantes/{idRestaurante}/eficiencia")
    public ResponseEntity<EficienciaResponseDto> consultarEficiencia(@PathVariable Long idRestaurante,
                                                                     Authentication authentication) {
        Long idPropietario = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(handler.consultarEficiencia(idRestaurante, idPropietario));
    }
}
