package com.plazoleta.plazoleta.infrastructure.input.rest;

import com.plazoleta.plazoleta.application.dto.PaginaResponse;
import com.plazoleta.plazoleta.application.dto.PedidoEntregaRequest;
import com.plazoleta.plazoleta.application.dto.PedidoRequest;
import com.plazoleta.plazoleta.application.dto.PedidoResponse;
import com.plazoleta.plazoleta.application.handler.PedidoHandler;
import com.plazoleta.plazoleta.domain.model.EstadoPedido;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos")
public class PedidoController {

    private final PedidoHandler handler;

    public PedidoController(PedidoHandler handler) {
        this.handler = handler;
    }

    @PostMapping
    @Operation(summary = "Realizar un pedido (HU 11) - solo CLIENTE")
    public ResponseEntity<PedidoResponse> crear(@RequestBody PedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(handler.crear(request));
    }

    @GetMapping
    @Operation(summary = "Listar los pedidos del restaurante del empleado por estado, paginado (HU 12) - solo EMPLEADO")
    public PaginaResponse<PedidoResponse> listarPorEstado(@RequestParam EstadoPedido estado,
                                                          @RequestParam(defaultValue = "0") int pagina,
                                                          @RequestParam(defaultValue = "10") int tamanio) {
        return handler.listarPorEstado(estado, pagina, tamanio);
    }

    @PutMapping("/{idPedido}/asignar")
    @Operation(summary = "Asignarse un pedido: pasa a EN_PREPARACION (HU 13) - solo EMPLEADO")
    public PedidoResponse asignarse(@PathVariable Long idPedido) {
        return handler.asignarse(idPedido);
    }

    @PutMapping("/{idPedido}/listo")
    @Operation(summary = "Marcar el pedido como LISTO y enviar el PIN por SMS (HU 14) - solo EMPLEADO")
    public PedidoResponse notificarListo(@PathVariable Long idPedido) {
        return handler.notificarListo(idPedido);
    }

    @PutMapping("/{idPedido}/entregar")
    @Operation(summary = "Entregar el pedido con el PIN del cliente: pasa a ENTREGADO (HU 15) - solo EMPLEADO")
    public PedidoResponse entregar(@PathVariable Long idPedido, @RequestBody PedidoEntregaRequest request) {
        return handler.entregar(idPedido, request);
    }

    @PutMapping("/{idPedido}/cancelar")
    @Operation(summary = "Cancelar el pedido, solo si sigue PENDIENTE (HU 16) - solo CLIENTE")
    public PedidoResponse cancelar(@PathVariable Long idPedido) {
        return handler.cancelar(idPedido);
    }
}
