package com.plazoleta.plazoleta.application.mapper;

import com.plazoleta.plazoleta.application.dto.EmpleadoRequest;
import com.plazoleta.plazoleta.application.dto.RestauranteRequest;
import com.plazoleta.plazoleta.application.dto.RestauranteResponse;
import com.plazoleta.plazoleta.application.dto.RestauranteResumenResponse;
import com.plazoleta.plazoleta.domain.model.DatosEmpleado;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import org.springframework.stereotype.Component;

@Component
public class RestauranteDtoMapper {

    public Restaurante toDomain(RestauranteRequest r) {
        return new Restaurante(null, r.nombre(), r.nit(), r.direccion(), r.telefono(), r.urlLogo(),
                r.idPropietario());
    }

    public RestauranteResponse toResponse(Restaurante r) {
        return new RestauranteResponse(r.getId(), r.getNombre(), r.getNit(), r.getDireccion(), r.getTelefono(),
                r.getUrlLogo(), r.getIdPropietario());
    }

    public RestauranteResumenResponse toResumen(Restaurante r) {
        return new RestauranteResumenResponse(r.getId(), r.getNombre(), r.getUrlLogo());
    }

    public DatosEmpleado toDatosEmpleado(EmpleadoRequest e) {
        return new DatosEmpleado(e.nombre(), e.apellido(), e.documento(), e.celular(), e.correo(), e.clave());
    }
}
