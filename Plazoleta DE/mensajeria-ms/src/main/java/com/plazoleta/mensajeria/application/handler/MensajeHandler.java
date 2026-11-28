package com.plazoleta.mensajeria.application.handler;

import com.plazoleta.mensajeria.application.dto.MensajeRequest;
import com.plazoleta.mensajeria.application.dto.MensajeResponse;
import com.plazoleta.mensajeria.domain.api.MensajeServicePort;
import com.plazoleta.mensajeria.domain.model.Mensaje;
import org.springframework.stereotype.Service;

@Service
public class MensajeHandler {

    private final MensajeServicePort mensajeServicePort;

    public MensajeHandler(MensajeServicePort mensajeServicePort) {
        this.mensajeServicePort = mensajeServicePort;
    }

    public MensajeResponse enviarSms(MensajeRequest request) {
        Mensaje mensaje = new Mensaje(request.celular(), request.mensaje());
        mensajeServicePort.enviarSms(mensaje);
        return new MensajeResponse("ENVIADO", mensaje.getCelular());
    }
}
