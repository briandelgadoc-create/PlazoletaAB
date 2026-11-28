package com.plazoleta.mensajeria.domain.api;

import com.plazoleta.mensajeria.domain.model.Mensaje;

public interface MensajeServicePort {
    void enviarSms(Mensaje mensaje);
}
