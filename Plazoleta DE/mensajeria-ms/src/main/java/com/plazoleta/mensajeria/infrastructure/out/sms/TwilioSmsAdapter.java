package com.plazoleta.mensajeria.infrastructure.out.sms;

import com.plazoleta.mensajeria.domain.exception.EnvioMensajeException;
import com.plazoleta.mensajeria.domain.model.Mensaje;
import com.plazoleta.mensajeria.domain.spi.SmsSenderPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Envío real por la API REST de Twilio. Se activa con mensajeria.proveedor=twilio */
@Component
@ConditionalOnProperty(name = "mensajeria.proveedor", havingValue = "twilio")
public class TwilioSmsAdapter implements SmsSenderPort {

    private final HttpClient client = HttpClient.newHttpClient();
    private final String accountSid;
    private final String authToken;
    private final String from;
    private final String codigoPais;

    public TwilioSmsAdapter(@Value("${twilio.account-sid}") String accountSid,
                            @Value("${twilio.auth-token}") String authToken,
                            @Value("${twilio.from}") String from,
                            @Value("${twilio.codigo-pais:+57}") String codigoPais) {
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.from = from;
        this.codigoPais = codigoPais;
    }

    @Override
    public void enviar(Mensaje mensaje) {
        String cuerpo = "To=" + codificar(normalizar(mensaje.getCelular()))
                + "&From=" + codificar(from)
                + "&Body=" + codificar(mensaje.getTexto());
        String credenciales = Base64.getEncoder()
                .encodeToString((accountSid + ":" + authToken).getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("https://api.twilio.com/2010-04-01/Accounts/" + accountSid + "/Messages.json"))
                .header("Authorization", "Basic " + credenciales)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo))
                .build();
        try {
            HttpResponse<String> respuesta = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() >= 300) {
                throw new EnvioMensajeException("El proveedor de SMS respondió con el código " + respuesta.statusCode());
            }
        } catch (IOException e) {
            throw new EnvioMensajeException("No fue posible comunicarse con el proveedor de SMS");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EnvioMensajeException("El envío del SMS fue interrumpido");
        }
    }

    /** Twilio exige formato internacional: si el número no trae +, se antepone el código del país. */
    private String normalizar(String celular) {
        return celular.startsWith("+") ? celular : codigoPais + celular;
    }

    private static String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
