package com.plazoleta.plazoleta.domain.spi;

import com.plazoleta.plazoleta.domain.model.DatosEmpleado;
import com.plazoleta.plazoleta.domain.model.UsuarioExterno;

/** Comunicación con el microservicio de Usuarios. */
public interface UsuarioClientPort {
    UsuarioExterno obtenerUsuario(Long idUsuario);
    /** Crea la cuenta del empleado y devuelve su id. */
    Long crearEmpleado(DatosEmpleado datos);
}
