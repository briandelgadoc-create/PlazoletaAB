package com.plazoleta.plazoleta.infrastructure.out.client;

import com.plazoleta.plazoleta.domain.exception.AccesoDenegadoException;
import com.plazoleta.plazoleta.domain.exception.ConflictoException;
import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;
import com.plazoleta.plazoleta.domain.exception.ServicioExternoException;
import com.plazoleta.plazoleta.domain.exception.UsuarioNoEncontradoException;
import com.plazoleta.plazoleta.domain.model.DatosEmpleado;
import com.plazoleta.plazoleta.domain.model.UsuarioExterno;
import com.plazoleta.plazoleta.domain.spi.UsuarioClientPort;
import com.plazoleta.plazoleta.infrastructure.security.TokenActual;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

/** Adaptador de salida hacia el microservicio de Usuarios (reenvía el token de la petición actual). */
@Component
public class UsuarioRestClientAdapter implements UsuarioClientPort {

    record UsuarioDto(Long id, String nombre, String apellido, String celular, String correo, String rol) {}

    private final RestClient restClient;

    public UsuarioRestClientAdapter(RestClient.Builder builder, @Value("${clients.usuarios.url}") String url) {
        this.restClient = builder.baseUrl(url).build();
    }

    @Override
    public UsuarioExterno obtenerUsuario(Long idUsuario) {
        try {
            UsuarioDto dto = restClient.get()
                    .uri("/api/v1/usuarios/{id}", idUsuario)
                    .header(HttpHeaders.AUTHORIZATION, TokenActual.encabezado())
                    .retrieve()
                    .body(UsuarioDto.class);
            if (dto == null) {
                throw new ServicioExternoException("El servicio de usuarios devolvió una respuesta vacía");
            }
            return new UsuarioExterno(dto.id(), dto.nombre(), dto.apellido(), dto.celular(), dto.correo(), dto.rol());
        } catch (HttpClientErrorException.NotFound e) {
            throw new UsuarioNoEncontradoException(idUsuario);
        } catch (RestClientException e) {
            throw new ServicioExternoException("No fue posible consultar el servicio de usuarios");
        }
    }

    @Override
    public Long crearEmpleado(DatosEmpleado datos) {
        Map<String, Object> cuerpo = Map.of(
                "nombre", datos.getNombre(),
                "apellido", datos.getApellido(),
                "documento", datos.getDocumento(),
                "celular", datos.getCelular(),
                "correo", datos.getCorreo(),
                "clave", datos.getClave());
        try {
            UsuarioDto dto = restClient.post()
                    .uri("/api/v1/usuarios/empleado")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, TokenActual.encabezado())
                    .body(cuerpo)
                    .retrieve()
                    .body(UsuarioDto.class);
            if (dto == null || dto.id() == null) {
                throw new ServicioExternoException("El servicio de usuarios no devolvió el id del empleado");
            }
            return dto.id();
        } catch (HttpClientErrorException e) {
            String mensaje = mensajeDe(e);
            int estado = e.getStatusCode().value();
            if (estado == 400) throw new DatosInvalidosException(mensaje);
            if (estado == 409) throw new ConflictoException(mensaje);
            if (estado == 401 || estado == 403) {
                throw new AccesoDenegadoException("El servicio de usuarios rechazó la creación del empleado");
            }
            throw new ServicioExternoException(mensaje);
        } catch (RestClientException e) {
            throw new ServicioExternoException("No fue posible comunicarse con el servicio de usuarios");
        }
    }

    private String mensajeDe(HttpClientErrorException e) {
        try {
            Map<?, ?> cuerpo = e.getResponseBodyAs(Map.class);
            Object mensaje = cuerpo == null ? null : cuerpo.get("mensaje");
            return mensaje != null ? mensaje.toString() : "Error en el servicio de usuarios";
        } catch (Exception ex) {
            return "Error en el servicio de usuarios";
        }
    }
}
