package com.plazoleta.mensajeria.infrastructure.input.rest;

import com.plazoleta.mensajeria.application.dto.MensajeRequest;
import com.plazoleta.mensajeria.application.dto.MensajeResponse;
import com.plazoleta.mensajeria.application.handler.MensajeHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/mensajes")
@Tag(name = "Mensajería")
public class MensajeController {

    private final MensajeHandler handler;

    public MensajeController(MensajeHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/sms")
    @Operation(summary = "Enviar un SMS (HU 14). Lo invoca el microservicio de Plazoleta")
    public MensajeResponse enviarSms(@RequestBody MensajeRequest request) {
        return handler.enviarSms(request);
    }
}
