package com.plazoleta.plazoleta.domain;

import com.plazoleta.plazoleta.domain.exception.AccesoDenegadoException;
import com.plazoleta.plazoleta.domain.exception.CategoriaNoEncontradaException;
import com.plazoleta.plazoleta.domain.exception.PlatoNoEncontradoException;
import com.plazoleta.plazoleta.domain.exception.RestauranteNoEncontradoException;
import com.plazoleta.plazoleta.domain.model.Categoria;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Plato;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import com.plazoleta.plazoleta.domain.spi.CategoriaPersistencePort;
import com.plazoleta.plazoleta.domain.spi.PlatoPersistencePort;
import com.plazoleta.plazoleta.domain.spi.RestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.UsuarioAutenticadoPort;
import com.plazoleta.plazoleta.domain.usecase.PlatoUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PlatoUseCaseTest {

    @Mock PlatoPersistencePort platoPersistence;
    @Mock RestaurantePersistencePort restaurantePersistence;
    @Mock CategoriaPersistencePort categoriaPersistence;
    @Mock UsuarioAutenticadoPort autenticado;

    PlatoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new PlatoUseCase(platoPersistence, restaurantePersistence, categoriaPersistence, autenticado);
        when(platoPersistence.guardar(any(Plato.class))).thenAnswer(i -> i.getArgument(0));
    }

    private void restauranteDelPropietario(Long idPropietario) {
        when(restaurantePersistence.buscarPorId(1L)).thenReturn(Optional.of(
                new Restaurante(1L, "Sabor", "900123456", "Calle 1", "3005698325", "http://logo.png", idPropietario)));
    }

    private Plato plato() {
        return new Plato(null, "Bandeja paisa", 20000, "Típico", "http://img.png", 2L, 1L, false);
    }

    @Test
    void propietarioCreaPlatoActivo() {
        restauranteDelPropietario(5L);
        when(autenticado.obtenerId()).thenReturn(5L);
        when(categoriaPersistence.buscarPorId(2L)).thenReturn(Optional.of(new Categoria(2L, "Platos fuertes", "x")));

        Plato creado = useCase.crear(plato());

        assertTrue(creado.isActivo());
    }

    @Test
    void noCreaPlatoEnRestauranteAjeno() {
        restauranteDelPropietario(5L);
        when(autenticado.obtenerId()).thenReturn(99L);

        assertThrows(AccesoDenegadoException.class, () -> useCase.crear(plato()));
        verify(platoPersistence, never()).guardar(any());
    }

    @Test
    void noCreaPlatoSiElRestauranteNoExiste() {
        assertThrows(RestauranteNoEncontradoException.class, () -> useCase.crear(plato()));
    }

    @Test
    void noCreaPlatoConCategoriaInexistente() {
        restauranteDelPropietario(5L);
        when(autenticado.obtenerId()).thenReturn(5L);
        assertThrows(CategoriaNoEncontradaException.class, () -> useCase.crear(plato()));
    }

    @Test
    void propietarioActualizaPrecioYDescripcion() {
        restauranteDelPropietario(5L);
        when(autenticado.obtenerId()).thenReturn(5L);
        when(platoPersistence.buscarPorId(10L)).thenReturn(Optional.of(plato()));

        Plato actualizado = useCase.actualizar(10L, 30000, "Nueva descripción");

        assertEquals(30000, actualizado.getPrecio());
        assertEquals("Nueva descripción", actualizado.getDescripcion());
    }

    @Test
    void noActualizaPlatoDeOtroRestaurante() {
        restauranteDelPropietario(5L);
        when(autenticado.obtenerId()).thenReturn(99L);
        when(platoPersistence.buscarPorId(10L)).thenReturn(Optional.of(plato()));

        assertThrows(AccesoDenegadoException.class, () -> useCase.actualizar(10L, 30000, "x"));
    }

    @Test
    void actualizarPlatoInexistenteFalla() {
        assertThrows(PlatoNoEncontradoException.class, () -> useCase.actualizar(10L, 30000, "x"));
    }

    @Test
    void propietarioDeshabilitaUnPlato() {
        restauranteDelPropietario(5L);
        when(autenticado.obtenerId()).thenReturn(5L);
        when(platoPersistence.buscarPorId(10L)).thenReturn(Optional.of(plato()));

        assertFalse(useCase.cambiarEstado(10L, false).isActivo());
    }

    @Test
    void listaElMenuDeUnRestaurante() {
        restauranteDelPropietario(5L);
        PageResult<Plato> pagina = new PageResult<>(List.of(plato()), 0, 10, 1, 1);
        when(platoPersistence.listarActivosPorRestaurante(1L, 2L, 0, 10)).thenReturn(pagina);

        assertEquals(1, useCase.listarPorRestaurante(1L, 2L, 0, 10).getContenido().size());
    }

    @Test
    void listarMenuDeRestauranteInexistenteFalla() {
        assertThrows(RestauranteNoEncontradoException.class, () -> useCase.listarPorRestaurante(1L, null, 0, 10));
    }
}
