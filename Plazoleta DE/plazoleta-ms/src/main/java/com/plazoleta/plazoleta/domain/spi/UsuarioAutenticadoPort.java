package com.plazoleta.plazoleta.domain.spi;

/** Permite al dominio saber quién hace la petición sin conocer Spring Security. */
public interface UsuarioAutenticadoPort {
    Long obtenerId();
}
