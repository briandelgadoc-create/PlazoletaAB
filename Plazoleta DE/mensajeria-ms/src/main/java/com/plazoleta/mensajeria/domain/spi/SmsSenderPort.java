package com.plazoleta.mensajeria.domain.spi;

import com.plazoleta.mensajeria.domain.model.Mensaje;

public interface SmsSenderPort {
    void enviar(Mensaje mensaje);
}
