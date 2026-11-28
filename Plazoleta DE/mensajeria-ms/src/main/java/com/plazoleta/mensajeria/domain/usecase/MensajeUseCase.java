package com.plazoleta.mensajeria.domain.usecase;

import com.plazoleta.mensajeria.domain.api.MensajeServicePort;
import com.plazoleta.mensajeria.domain.model.Mensaje;
import com.plazoleta.mensajeria.domain.spi.SmsSenderPort;

public class MensajeUseCase implements MensajeServicePort {

    private final SmsSenderPort smsSenderPort;

    public MensajeUseCase(SmsSenderPort smsSenderPort) {
        this.smsSenderPort = smsSenderPort;
    }

    @Override
    public void enviarSms(Mensaje mensaje) {
        smsSenderPort.enviar(mensaje);
    }
}
