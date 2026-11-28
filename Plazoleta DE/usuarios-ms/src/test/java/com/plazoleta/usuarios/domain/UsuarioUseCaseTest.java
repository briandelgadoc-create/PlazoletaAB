package com.plazoleta.usuarios.domain;

import com.plazoleta.usuarios.domain.exception.DatosInvalidosException;
import com.plazoleta.usuarios.domain.exception.RolNoEncontradoException;
import com.plazoleta.usuarios.domain.exception.UsuarioDuplicadoException;
import com.plazoleta.usuarios.domain.exception.UsuarioNoEncontradoException;
import com.plazoleta.usuarios.domain.model.NombreRol;
import com.plazoleta.usuarios.domain.model.Rol;
import com.plazoleta.usuarios.domain.model.Usuario;
import com.plazoleta.usuarios.domain.spi.ClaveEncoderPort;
import com.plazoleta.usuarios.domain.spi.RolPersistencePort;
import com.plazoleta.usuarios.domain.spi.UsuarioPersistencePort;
import com.plazoleta.usuarios.domain.usecase.UsuarioUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioUseCaseTest {

    @Mock UsuarioPersistencePort usuarioPersistence;
    @Mock RolPersistencePort rolPersistence;
    @Mock ClaveEncoderPort claveEncoder;

    UsuarioUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new UsuarioUseCase(usuarioPersistence, rolPersistence, claveEncoder);
    }

    private Usuario usuario(LocalDate nacimiento) {
        return new Usuario(null, "Ana", "Pérez", "123456789", "+573005698325", nacimiento,
                "ana@correo.com", "Clave123", null);
    }

    private void rolDisponible(NombreRol nombre) {
        when(rolPersistence.buscarPorNombre(nombre)).thenReturn(Optional.of(new Rol(1L, nombre)));
        when(claveEncoder.cifrar("Clave123")).thenReturn("HASH");
        when(usuarioPersistence.guardar(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void creaPropietarioConRolYClaveCifrada() {
        rolDisponible(NombreRol.PROPIETARIO);

        Usuario creado = useCase.crearPropietario(usuario(LocalDate.of(1990, 5, 20)));

        assertEquals(NombreRol.PROPIETARIO, creado.getRol().getNombre());
        assertEquals("HASH", creado.getClave());
    }

    @Test
    void rechazaPropietarioMenorDeEdad() {
        assertThrows(DatosInvalidosException.class,
                () -> useCase.crearPropietario(usuario(LocalDate.now().minusYears(17))));
        verify(usuarioPersistence, never()).guardar(any());
    }

    @Test
    void rechazaPropietarioSinFechaDeNacimiento() {
        assertThrows(DatosInvalidosException.class, () -> useCase.crearPropietario(usuario(null)));
        verify(usuarioPersistence, never()).guardar(any());
    }

    @Test
    void creaEmpleadoConRolEmpleado() {
        rolDisponible(NombreRol.EMPLEADO);
        assertEquals(NombreRol.EMPLEADO, useCase.crearEmpleado(usuario(null)).getRol().getNombre());
    }

    @Test
    void creaClienteConRolCliente() {
        rolDisponible(NombreRol.CLIENTE);
        assertEquals(NombreRol.CLIENTE, useCase.crearCliente(usuario(null)).getRol().getNombre());
    }

    @Test
    void rechazaCorreoDuplicado() {
        when(usuarioPersistence.existePorCorreo("ana@correo.com")).thenReturn(true);
        assertThrows(UsuarioDuplicadoException.class, () -> useCase.crearCliente(usuario(null)));
        verify(usuarioPersistence, never()).guardar(any());
    }

    @Test
    void rechazaDocumentoDuplicado() {
        when(usuarioPersistence.existePorDocumento("123456789")).thenReturn(true);
        assertThrows(UsuarioDuplicadoException.class, () -> useCase.crearCliente(usuario(null)));
        verify(usuarioPersistence, never()).guardar(any());
    }

    @Test
    void fallaSiElRolNoExiste() {
        assertThrows(RolNoEncontradoException.class, () -> useCase.crearCliente(usuario(null)));
    }

    @Test
    void obtenerPorIdInexistenteLanzaExcepcion() {
        assertThrows(UsuarioNoEncontradoException.class, () -> useCase.obtenerPorId(99L));
    }
}
