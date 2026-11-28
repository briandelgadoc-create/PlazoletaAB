package com.plazoleta.plazoleta.domain;

import com.plazoleta.plazoleta.domain.exception.AccesoDenegadoException;
import com.plazoleta.plazoleta.domain.exception.RestauranteNoEncontradoException;
import com.plazoleta.plazoleta.domain.model.DatosEmpleado;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import com.plazoleta.plazoleta.domain.spi.EmpleadoRestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.RestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.UsuarioAutenticadoPort;
import com.plazoleta.plazoleta.domain.spi.UsuarioClientPort;
import com.plazoleta.plazoleta.domain.usecase.EmpleadoUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EmpleadoUseCaseTest {

    @Mock RestaurantePersistencePort restaurantePersistence;
    @Mock EmpleadoRestaurantePersistencePort empleadoRestaurante;
    @Mock UsuarioClientPort usuarioClient;
    @Mock UsuarioAutenticadoPort autenticado;

    EmpleadoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new EmpleadoUseCase(restaurantePersistence, empleadoRestaurante, usuarioClient, autenticado);
    }

    private DatosEmpleado datos() {
        return new DatosEmpleado("Luis", "Gómez", "555666777", "3001234567", "luis@correo.com", "Clave123");
    }

    private void restauranteDelPropietario(Long idPropietario) {
        when(restaurantePersistence.buscarPorId(1L)).thenReturn(Optional.of(
                new Restaurante(1L, "Sabor", "900123456", "Calle 1", "3005698325", "http://logo.png", idPropietario)));
    }

    @Test
    void propietarioCreaEmpleadoYQuedaAsociado() {
        restauranteDelPropietario(5L);
        when(autenticado.obtenerId()).thenReturn(5L);
        when(usuarioClient.crearEmpleado(any())).thenReturn(77L);

        assertEquals(77L, useCase.crearEmpleado(1L, datos()));
        verify(empleadoRestaurante).guardar(1L, 77L);
    }

    @Test
    void otroPropietarioNoPuedeCrearEmpleados() {
        restauranteDelPropietario(5L);
        when(autenticado.obtenerId()).thenReturn(99L);

        assertThrows(AccesoDenegadoException.class, () -> useCase.crearEmpleado(1L, datos()));
        verify(usuarioClient, never()).crearEmpleado(any());
    }

    @Test
    void restauranteInexistenteFalla() {
        assertThrows(RestauranteNoEncontradoException.class, () -> useCase.crearEmpleado(1L, datos()));
    }
}
