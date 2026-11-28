package com.plazoleta.plazoleta.domain.spi;

/** Comunicación con el microservicio de Mensajería. */
public interface MensajeriaClientPort {
    void enviarSms(String celular, String mensaje);
}
