package com.plazoleta.usuarios.domain;

import com.plazoleta.usuarios.domain.exception.DatosInvalidosException;
import com.plazoleta.usuarios.domain.model.Usuario;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    private Usuario crear(String nombre, String documento, String celular, String correo, LocalDate nacimiento) {
        return new Usuario(null, nombre, "Pérez", documento, celular, nacimiento, correo, "Clave123", null);
    }

    @Test
    void creaUsuarioValido() {
        Usuario u = crear("Ana", "123456789", "+573005698325", "ana@correo.com", LocalDate.of(1990, 5, 20));
        assertEquals("Ana", u.getNombre());
        assertTrue(u.esMayorDeEdad());
    }

    @Test
    void rechazaNombreVacio() {
        assertThrows(DatosInvalidosException.class,
                () -> crear(" ", "123456789", "+573005698325", "ana@correo.com", null));
    }

    @Test
    void rechazaDocumentoNoNumerico() {
        assertThrows(DatosInvalidosException.class,
                () -> crear("Ana", "12A456", "+573005698325", "ana@correo.com", null));
    }

    @Test
    void rechazaCelularConLetras() {
        assertThrows(DatosInvalidosException.class,
                () -> crear("Ana", "123456789", "30056abc", "ana@correo.com", null));
    }

    @Test
    void rechazaCelularConMasDe13Caracteres() {
        assertThrows(DatosInvalidosException.class,
                () -> crear("Ana", "123456789", "+5730056983251234", "ana@correo.com", null));
    }

    @Test
    void rechazaCorreoInvalido() {
        assertThrows(DatosInvalidosException.class,
                () -> crear("Ana", "123456789", "+573005698325", "correo-malo", null));
    }

    @Test
    void rechazaFechaDeNacimientoFutura() {
        assertThrows(DatosInvalidosException.class,
                () -> crear("Ana", "123456789", "+573005698325", "ana@correo.com", LocalDate.now().plusDays(1)));
    }

    @Test
    void menorDeEdadNoEsMayorDeEdad() {
        Usuario u = crear("Ana", "123456789", "+573005698325", "ana@correo.com", LocalDate.now().minusYears(17));
        assertFalse(u.esMayorDeEdad());
    }
}
