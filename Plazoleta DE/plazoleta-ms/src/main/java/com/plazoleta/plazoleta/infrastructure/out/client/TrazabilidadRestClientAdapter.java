package com.plazoleta.plazoleta.infrastructure.out.client;

import com.plazoleta.plazoleta.domain.exception.ServicioExternoException;
import com.plazoleta.plazoleta.domain.model.CambioEstadoPedido;
import com.plazoleta.plazoleta.domain.spi.TrazabilidadClientPort;
import com.plazoleta.plazoleta.infrastructure.security.TokenActual;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.Map;

/** Adaptador de salida hacia el microservicio de Trazabilidad (HU 17). */
@Component
public class TrazabilidadRestClientAdapter implements TrazabilidadClientPort {

    private final RestClient restClient;

    public TrazabilidadRestClientAdapter(RestClient.Builder builder, @Value("${clients.trazabilidad.url}") String url) {
        this.restClient = builder.baseUrl(url).build();
    }

    @Override
    public void registrarCambioEstado(CambioEstadoPedido cambio) {
        // HashMap y no Map.of: idEmpleado y estadoAnterior pueden ser null
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("idPedido", cambio.idPedido());
        cuerpo.put("idCliente", cambio.idCliente());
        cuerpo.put("idRestaurante", cambio.idRestaurante());
        cuerpo.put("idPropietario", cambio.idPropietario());
        cuerpo.put("idEmpleado", cambio.idEmpleado());
        cuerpo.put("estadoAnterior", cambio.estadoAnterior() == null ? null : cambio.estadoAnterior().name());
        cuerpo.put("estadoNuevo", cambio.estadoNuevo() == null ? null : cambio.estadoNuevo().name());
        try {
            restClient.post()
                    .uri("/api/v1/trazabilidad")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, TokenActual.encabezado())
                    .body(cuerpo)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new ServicioExternoException("No fue posible registrar la trazabilidad del pedido");
        }
    }
}
