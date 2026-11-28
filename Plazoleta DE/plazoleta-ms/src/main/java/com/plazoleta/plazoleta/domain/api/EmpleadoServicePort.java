package com.plazoleta.plazoleta.domain.api;

import com.plazoleta.plazoleta.domain.model.DatosEmpleado;

public interface EmpleadoServicePort {
    /** Crea la cuenta del empleado y lo asocia al restaurante. Devuelve el id del empleado. */
    Long crearEmpleado(Long idRestaurante, DatosEmpleado datos);
}
