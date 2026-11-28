package com.plazoleta.mensajeria.domain;

import com.plazoleta.mensajeria.domain.model.Mensaje;
import com.plazoleta.mensajeria.domain.spi.SmsSenderPort;
import com.plazoleta.mensajeria.domain.usecase.MensajeUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MensajeUseCaseTest {

    @Mock SmsSenderPort smsSender;

    @Test
    void enviaElSmsPorElPuertoDeSalida() {
        MensajeUseCase useCase = new MensajeUseCase(smsSender);
        Mensaje mensaje = new Mensaje("3001234567", "Tu PIN es 123456");

        useCase.enviarSms(mensaje);

        verify(smsSender).enviar(mensaje);
    }
}
