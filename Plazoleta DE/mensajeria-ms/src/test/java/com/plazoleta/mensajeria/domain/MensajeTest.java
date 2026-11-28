package com.plazoleta.mensajeria.domain;

import com.plazoleta.mensajeria.domain.exception.DatosInvalidosException;
import com.plazoleta.mensajeria.domain.model.Mensaje;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MensajeTest {

    @Test
    void creaMensajeValido() {
        Mensaje m = new Mensaje("+573005698325", "Tu pedido está listo");
        assertEquals("+573005698325", m.getCelular());
    }

    @Test
    void rechazaCelularVacio() {
        assertThrows(DatosInvalidosException.class, () -> new Mensaje(" ", "hola"));
    }

    @Test
    void rechazaCelularConLetras() {
        assertThrows(DatosInvalidosException.class, () -> new Mensaje("300abc", "hola"));
    }

    @Test
    void rechazaCelularConMasDe13Caracteres() {
        assertThrows(DatosInvalidosException.class, () -> new Mensaje("+5730056983251234", "hola"));
    }

    @Test
    void rechazaTextoVacio() {
        assertThrows(DatosInvalidosException.class, () -> new Mensaje("3001234567", ""));
    }

    @Test
    void rechazaTextoMuyLargo() {
        assertThrows(DatosInvalidosException.class, () -> new Mensaje("3001234567", "x".repeat(321)));
    }
}
