package com.plazoleta.usuarios.domain;

import com.plazoleta.usuarios.domain.exception.CredencialesInvalidasException;
import com.plazoleta.usuarios.domain.model.NombreRol;
import com.plazoleta.usuarios.domain.model.Rol;
import com.plazoleta.usuarios.domain.model.Usuario;
import com.plazoleta.usuarios.domain.spi.ClaveEncoderPort;
import com.plazoleta.usuarios.domain.spi.TokenPort;
import com.plazoleta.usuarios.domain.spi.UsuarioPersistencePort;
import com.plazoleta.usuarios.domain.usecase.AutenticacionUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutenticacionUseCaseTest {

    @Mock UsuarioPersistencePort usuarioPersistence;
    @Mock ClaveEncoderPort claveEncoder;
    @Mock TokenPort tokenPort;

    AutenticacionUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AutenticacionUseCase(usuarioPersistence, claveEncoder, tokenPort);
    }

    private Usuario usuarioGuardado() {
        return new Usuario(1L, "Ana", "Pérez", "123456789", "+573005698325", null,
                "ana@correo.com", "HASH", new Rol(4L, NombreRol.CLIENTE));
    }

    @Test
    void loginCorrectoDevuelveToken() {
        Usuario u = usuarioGuardado();
        when(usuarioPersistence.buscarPorCorreo("ana@correo.com")).thenReturn(Optional.of(u));
        when(claveEncoder.coincide("Clave123", "HASH")).thenReturn(true);
        when(tokenPort.generar(u)).thenReturn("TOKEN");

        assertEquals("TOKEN", useCase.login("ana@correo.com", "Clave123"));
    }

    @Test
    void loginConCorreoInexistenteFalla() {
        assertThrows(CredencialesInvalidasException.class, () -> useCase.login("nadie@correo.com", "x"));
    }

    @Test
    void loginConClaveIncorrectaFalla() {
        when(usuarioPersistence.buscarPorCorreo("ana@correo.com")).thenReturn(Optional.of(usuarioGuardado()));
        when(claveEncoder.coincide("mala", "HASH")).thenReturn(false);

        assertThrows(CredencialesInvalidasException.class, () -> useCase.login("ana@correo.com", "mala"));
    }

    @Test
    void loginConDatosNulosFalla() {
        assertThrows(CredencialesInvalidasException.class, () -> useCase.login(null, null));
    }
}
