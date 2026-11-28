package com.plazoleta.plazoleta.infrastructure.out.client;

import com.plazoleta.plazoleta.domain.exception.ServicioExternoException;
import com.plazoleta.plazoleta.domain.spi.MensajeriaClientPort;
import com.plazoleta.plazoleta.infrastructure.security.TokenActual;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/** Adaptador de salida hacia el microservicio de Mensajería. */
@Component
public class MensajeriaRestClientAdapter implements MensajeriaClientPort {

    private final RestClient restClient;

    public MensajeriaRestClientAdapter(RestClient.Builder builder, @Value("${clients.mensajeria.url}") String url) {
        this.restClient = builder.baseUrl(url).build();
    }

    @Override
    public void enviarSms(String celular, String mensaje) {
        try {
            restClient.post()
                    .uri("/api/v1/mensajes/sms")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, TokenActual.encabezado())
                    .body(Map.of("celular", celular, "mensaje", mensaje))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new ServicioExternoException("No fue posible enviar la notificación al cliente");
        }
    }
}
