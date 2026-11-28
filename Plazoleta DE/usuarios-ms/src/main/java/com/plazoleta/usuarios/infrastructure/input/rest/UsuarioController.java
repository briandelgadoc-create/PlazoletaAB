package com.plazoleta.usuarios.infrastructure.input.rest;

import com.plazoleta.usuarios.application.dto.RolUsuarioResponse;
import com.plazoleta.usuarios.application.dto.UsuarioRequest;
import com.plazoleta.usuarios.application.dto.UsuarioResponse;
import com.plazoleta.usuarios.application.handler.UsuarioHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios")
public class UsuarioController {

    private final UsuarioHandler handler;

    public UsuarioController(UsuarioHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/propietario")
    @Operation(summary = "Crear propietario (HU 1) - solo ADMINISTRADOR")
    public ResponseEntity<UsuarioResponse> crearPropietario(@RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(handler.crearPropietario(request));
    }

    @PostMapping("/empleado")
    @Operation(summary = "Crear empleado (HU 6) - solo PROPIETARIO")
    public ResponseEntity<UsuarioResponse> crearEmpleado(@RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(handler.crearEmpleado(request));
    }

    @PostMapping("/cliente")
    @Operation(summary = "Crear cuenta de cliente (HU 8) - público")
    public ResponseEntity<UsuarioResponse> crearCliente(@RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(handler.crearCliente(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un usuario por id (lo usa el microservicio de Plazoleta)")
    public UsuarioResponse obtenerPorId(@PathVariable Long id) {
        return handler.obtenerPorId(id);
    }

    @GetMapping("/{id}/rol")
    @Operation(summary = "Consultar el rol de un usuario (lo usa el microservicio de Plazoleta, HU 2)")
    public RolUsuarioResponse obtenerRol(@PathVariable Long id) {
        return handler.obtenerRol(id);
    }
}
