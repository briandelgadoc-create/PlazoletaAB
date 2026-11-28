package com.plazoleta.mensajeria.infrastructure.out.sms;

import com.plazoleta.mensajeria.domain.model.Mensaje;
import com.plazoleta.mensajeria.domain.spi.SmsSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Proveedor simulado: escribe el SMS en la consola. Es el valor por defecto para desarrollo. */
@Component
@ConditionalOnProperty(name = "mensajeria.proveedor", havingValue = "log", matchIfMissing = true)
public class LogSmsAdapter implements SmsSenderPort {

    private static final Logger log = LoggerFactory.getLogger(LogSmsAdapter.class);

    @Override
    public void enviar(Mensaje mensaje) {
        log.info("=== SMS SIMULADO === para {} -> {}", mensaje.getCelular(), mensaje.getTexto());
    }
}
