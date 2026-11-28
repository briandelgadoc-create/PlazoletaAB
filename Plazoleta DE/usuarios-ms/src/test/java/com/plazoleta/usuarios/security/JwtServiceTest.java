package com.plazoleta.usuarios.security;

import com.plazoleta.usuarios.domain.model.NombreRol;
import com.plazoleta.usuarios.domain.model.Rol;
import com.plazoleta.usuarios.domain.model.Usuario;
import com.plazoleta.usuarios.infrastructure.security.JwtService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "clave-de-prueba-con-al-menos-32-caracteres-ok";

    private Usuario usuario() {
        return new Usuario(7L, "Ana", "Pérez", "123456789", "+573005698325", null,
                "ana@correo.com", "HASH", new Rol(2L, NombreRol.PROPIETARIO));
    }

    @Test
    void generaYLeeUnTokenValido() {
        JwtService jwt = new JwtService(SECRET, 60);
        String token = jwt.generar(usuario());

        JwtService.TokenInfo info = jwt.leer(token).orElseThrow();
        assertEquals(7L, info.id());
        assertEquals("ana@correo.com", info.correo());
        assertEquals("PROPIETARIO", info.rol());
    }

    @Test
    void rechazaUnTokenManipulado() {
        JwtService jwt = new JwtService(SECRET, 60);
        assertTrue(jwt.leer(jwt.generar(usuario()) + "x").isEmpty());
    }

    @Test
    void rechazaUnTokenFirmadoConOtraClave() {
        String token = new JwtService(SECRET, 60).generar(usuario());
        JwtService otro = new JwtService("otra-clave-distinta-con-mas-de-32-caracteres!!", 60);
        assertTrue(otro.leer(token).isEmpty());
    }

    @Test
    void rechazaUnTokenExpirado() {
        JwtService jwt = new JwtService(SECRET, -1);
        assertTrue(jwt.leer(jwt.generar(usuario())).isEmpty());
    }
}
