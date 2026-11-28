package com.plazoleta.plazoleta.domain;

import com.plazoleta.plazoleta.domain.exception.ConflictoException;
import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;
import com.plazoleta.plazoleta.domain.exception.UsuarioNoEncontradoException;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import com.plazoleta.plazoleta.domain.model.UsuarioExterno;
import com.plazoleta.plazoleta.domain.spi.RestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.UsuarioClientPort;
import com.plazoleta.plazoleta.domain.usecase.RestauranteUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RestauranteUseCaseTest {

    @Mock RestaurantePersistencePort restaurantePersistence;
    @Mock UsuarioClientPort usuarioClient;

    RestauranteUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RestauranteUseCase(restaurantePersistence, usuarioClient);
        when(restaurantePersistence.guardar(any(Restaurante.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Restaurante restaurante() {
        return new Restaurante(null, "Sabor Caribe", "900123456", "Calle 1", "+573005698325", "http://logo.png", 5L);
    }

    private UsuarioExterno usuario(String rol) {
        return new UsuarioExterno(5L, "Ana", "Pérez", "3001234567", "ana@correo.com", rol);
    }

    @Test
    void creaRestauranteSiElUsuarioEsPropietario() {
        when(usuarioClient.obtenerUsuario(5L)).thenReturn(usuario("PROPIETARIO"));
        assertEquals("Sabor Caribe", useCase.crear(restaurante()).getNombre());
    }

    @Test
    void rechazaSiElUsuarioNoEsPropietario() {
        when(usuarioClient.obtenerUsuario(5L)).thenReturn(usuario("CLIENTE"));
        assertThrows(DatosInvalidosException.class, () -> useCase.crear(restaurante()));
        verify(restaurantePersistence, never()).guardar(any());
    }

    @Test
    void rechazaSiElUsuarioNoExiste() {
        when(usuarioClient.obtenerUsuario(5L)).thenThrow(new UsuarioNoEncontradoException(5L));
        assertThrows(UsuarioNoEncontradoException.class, () -> useCase.crear(restaurante()));
    }

    @Test
    void rechazaNitDuplicado() {
        when(usuarioClient.obtenerUsuario(5L)).thenReturn(usuario("PROPIETARIO"));
        when(restaurantePersistence.existePorNit("900123456")).thenReturn(true);
        assertThrows(ConflictoException.class, () -> useCase.crear(restaurante()));
    }

    @Test
    void listaRestaurantesPaginados() {
        PageResult<Restaurante> pagina = new PageResult<>(List.of(restaurante()), 0, 10, 1, 1);
        when(restaurantePersistence.listar(0, 10)).thenReturn(pagina);
        assertEquals(1, useCase.listar(0, 10).getTotalElementos());
    }

    @Test
    void listarConPaginaInvalidaFalla() {
        assertThrows(DatosInvalidosException.class, () -> useCase.listar(-1, 10));
    }
}
