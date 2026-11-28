package com.plazoleta.plazoleta.domain;

import com.plazoleta.plazoleta.domain.exception.AccesoDenegadoException;
import com.plazoleta.plazoleta.domain.exception.ConflictoException;
import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;
import com.plazoleta.plazoleta.domain.exception.RestauranteNoEncontradoException;
import com.plazoleta.plazoleta.domain.exception.ServicioExternoException;
import com.plazoleta.plazoleta.domain.model.CambioEstadoPedido;
import com.plazoleta.plazoleta.domain.model.EstadoPedido;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Pedido;
import com.plazoleta.plazoleta.domain.model.PedidoPlato;
import com.plazoleta.plazoleta.domain.model.Plato;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import com.plazoleta.plazoleta.domain.model.UsuarioExterno;
import com.plazoleta.plazoleta.domain.spi.EmpleadoRestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.MensajeriaClientPort;
import com.plazoleta.plazoleta.domain.spi.PedidoPersistencePort;
import com.plazoleta.plazoleta.domain.spi.PinGeneratorPort;
import com.plazoleta.plazoleta.domain.spi.PlatoPersistencePort;
import com.plazoleta.plazoleta.domain.spi.RestaurantePersistencePort;
import com.plazoleta.plazoleta.domain.spi.TrazabilidadClientPort;
import com.plazoleta.plazoleta.domain.spi.UsuarioAutenticadoPort;
import com.plazoleta.plazoleta.domain.spi.UsuarioClientPort;
import com.plazoleta.plazoleta.domain.usecase.PedidoUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PedidoUseCaseTest {

    @Mock PedidoPersistencePort pedidoPersistence;
    @Mock RestaurantePersistencePort restaurantePersistence;
    @Mock PlatoPersistencePort platoPersistence;
    @Mock EmpleadoRestaurantePersistencePort empleadoRestaurante;
    @Mock UsuarioClientPort usuarioClient;
    @Mock MensajeriaClientPort mensajeriaClient;
    @Mock UsuarioAutenticadoPort autenticado;
    @Mock PinGeneratorPort pinGenerator;
    @Mock TrazabilidadClientPort trazabilidadClient;

    PedidoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new PedidoUseCase(pedidoPersistence, restaurantePersistence, platoPersistence, empleadoRestaurante,
                usuarioClient, mensajeriaClient, autenticado, pinGenerator, trazabilidadClient);
        when(pedidoPersistence.guardar(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));
    }

    // ----- helpers -----
    private Restaurante restaurante() {
        return new Restaurante(1L, "Sabor", "900123456", "Calle 1", "3005698325", "http://logo.png", 5L);
    }

    private Plato plato(Long idRestaurante, boolean activo) {
        return new Plato(100L, "Bandeja", 20000, "Típico", "http://img.png", 2L, idRestaurante, activo);
    }

    private Pedido pedido(EstadoPedido estado, Long chef, Long idRestaurante) {
        return new Pedido(50L, 10L, idRestaurante, LocalDateTime.now(), estado, chef, null,
                List.of(new PedidoPlato(100L, 2)));
    }

    private void clienteConRestauranteYPlato(Plato plato) {
        when(autenticado.obtenerId()).thenReturn(10L);
        when(restaurantePersistence.buscarPorId(1L)).thenReturn(Optional.of(restaurante()));
        when(platoPersistence.buscarPorId(100L)).thenReturn(Optional.of(plato));
    }

    private void empleadoDelRestaurante(Long idEmpleado, Long idRestaurante) {
        when(autenticado.obtenerId()).thenReturn(idEmpleado);
        when(empleadoRestaurante.buscarIdRestaurantePorEmpleado(idEmpleado)).thenReturn(Optional.of(idRestaurante));
    }

    // ----- HU 11 -----
    @Test
    void clienteCreaPedidoPendiente() {
        clienteConRestauranteYPlato(plato(1L, true));

        Pedido creado = useCase.crear(1L, List.of(new PedidoPlato(100L, 2)));

        assertEquals(EstadoPedido.PENDIENTE, creado.getEstado());
        assertEquals(10L, creado.getIdCliente());
        assertNull(creado.getIdChef());
    }

    @Test
    void rechazaPedidoSiElClienteTienePedidoEnCurso() {
        clienteConRestauranteYPlato(plato(1L, true));
        when(pedidoPersistence.clienteTienePedidoEnCurso(10L)).thenReturn(true);

        assertThrows(ConflictoException.class, () -> useCase.crear(1L, List.of(new PedidoPlato(100L, 1))));
        verify(pedidoPersistence, never()).guardar(any());
    }

    @Test
    void rechazaPlatoDeOtroRestaurante() {
        clienteConRestauranteYPlato(plato(2L, true));
        assertThrows(DatosInvalidosException.class, () -> useCase.crear(1L, List.of(new PedidoPlato(100L, 1))));
    }

    @Test
    void rechazaPlatoInactivo() {
        clienteConRestauranteYPlato(plato(1L, false));
        assertThrows(DatosInvalidosException.class, () -> useCase.crear(1L, List.of(new PedidoPlato(100L, 1))));
    }

    @Test
    void rechazaPedidoDeRestauranteInexistente() {
        when(autenticado.obtenerId()).thenReturn(10L);
        assertThrows(RestauranteNoEncontradoException.class, () -> useCase.crear(1L, List.of(new PedidoPlato(100L, 1))));
    }

    // ----- HU 12 -----
    @Test
    void empleadoListaPedidosDeSuRestaurante() {
        empleadoDelRestaurante(7L, 1L);
        PageResult<Pedido> pagina = new PageResult<>(List.of(pedido(EstadoPedido.PENDIENTE, null, 1L)), 0, 10, 1, 1);
        when(pedidoPersistence.listarPorRestauranteYEstado(1L, EstadoPedido.PENDIENTE, 0, 10)).thenReturn(pagina);

        assertEquals(1, useCase.listarPorEstado(EstadoPedido.PENDIENTE, 0, 10).getContenido().size());
    }

    @Test
    void empleadoSinRestauranteNoPuedeListar() {
        when(autenticado.obtenerId()).thenReturn(7L);
        assertThrows(AccesoDenegadoException.class, () -> useCase.listarPorEstado(EstadoPedido.PENDIENTE, 0, 10));
    }

    // ----- HU 13 -----
    @Test
    void empleadoSeAsignaAlPedido() {
        empleadoDelRestaurante(7L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.PENDIENTE, null, 1L)));

        Pedido asignado = useCase.asignarse(50L);

        assertEquals(EstadoPedido.EN_PREPARACION, asignado.getEstado());
        assertEquals(7L, asignado.getIdChef());
    }

    @Test
    void noSeAsignaUnPedidoDeOtroRestaurante() {
        empleadoDelRestaurante(7L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.PENDIENTE, null, 2L)));

        assertThrows(AccesoDenegadoException.class, () -> useCase.asignarse(50L));
    }

    // ----- HU 14 -----
    @Test
    void marcarListoGeneraPinYEnviaSms() {
        empleadoDelRestaurante(7L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.EN_PREPARACION, 7L, 1L)));
        when(pinGenerator.generar()).thenReturn("123456");
        when(usuarioClient.obtenerUsuario(10L)).thenReturn(
                new UsuarioExterno(10L, "Luis", "Gómez", "3001234567", "luis@correo.com", "CLIENTE"));

        Pedido listo = useCase.notificarListo(50L);

        assertEquals(EstadoPedido.LISTO, listo.getEstado());
        assertEquals("123456", listo.getPin());
        verify(mensajeriaClient).enviarSms(eq("3001234567"), contains("123456"));
    }

    @Test
    void siFallaElSmsLaExcepcionSePropagaParaRevertirLaTransaccion() {
        empleadoDelRestaurante(7L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.EN_PREPARACION, 7L, 1L)));
        when(pinGenerator.generar()).thenReturn("123456");
        when(usuarioClient.obtenerUsuario(10L)).thenReturn(
                new UsuarioExterno(10L, "Luis", "Gómez", "3001234567", "luis@correo.com", "CLIENTE"));
        doThrow(new ServicioExternoException("sin servicio")).when(mensajeriaClient).enviarSms(any(), any());

        assertThrows(ServicioExternoException.class, () -> useCase.notificarListo(50L));
    }

    @Test
    void noSeMarcaListoUnPedidoPendiente() {
        empleadoDelRestaurante(7L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.PENDIENTE, null, 1L)));

        assertThrows(ConflictoException.class, () -> useCase.notificarListo(50L));
        verify(mensajeriaClient, never()).enviarSms(any(), any());
    }

    @Test
    void otroEmpleadoNoPuedeMarcarListoElPedidoAsignado() {
        empleadoDelRestaurante(8L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.EN_PREPARACION, 7L, 1L)));

        assertThrows(AccesoDenegadoException.class, () -> useCase.notificarListo(50L));
        verify(mensajeriaClient, never()).enviarSms(any(), any());
    }

    // ----- HU 15 -----
    private Pedido pedidoListo(String pin) {
        return new Pedido(50L, 10L, 1L, LocalDateTime.now(), EstadoPedido.LISTO, 7L, pin,
                List.of(new PedidoPlato(100L, 2)));
    }

    @Test
    void empleadoEntregaElPedidoConElPinCorrecto() {
        empleadoDelRestaurante(7L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedidoListo("123456")));

        Pedido entregado = useCase.entregar(50L, "123456");

        assertEquals(EstadoPedido.ENTREGADO, entregado.getEstado());
        verify(trazabilidadClient).registrarCambioEstado(any(CambioEstadoPedido.class));
    }

    @Test
    void noSeEntregaConPinIncorrecto() {
        empleadoDelRestaurante(7L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedidoListo("123456")));

        assertThrows(DatosInvalidosException.class, () -> useCase.entregar(50L, "000000"));
        verify(pedidoPersistence, never()).guardar(any());
        verify(trazabilidadClient, never()).registrarCambioEstado(any());
    }

    @Test
    void noSeEntregaUnPedidoQueNoEstaListo() {
        empleadoDelRestaurante(7L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.EN_PREPARACION, 7L, 1L)));

        assertThrows(ConflictoException.class, () -> useCase.entregar(50L, "123456"));
    }

    @Test
    void noSeEntregaUnPedidoDeOtroRestaurante() {
        empleadoDelRestaurante(7L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.LISTO, 7L, 2L)));

        assertThrows(AccesoDenegadoException.class, () -> useCase.entregar(50L, "123456"));
    }

    // ----- HU 16 -----
    @Test
    void clienteCancelaSuPedidoPendiente() {
        when(autenticado.obtenerId()).thenReturn(10L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.PENDIENTE, null, 1L)));

        Pedido cancelado = useCase.cancelar(50L);

        assertEquals(EstadoPedido.CANCELADO, cancelado.getEstado());
        verify(trazabilidadClient).registrarCambioEstado(any(CambioEstadoPedido.class));
    }

    @Test
    void noSeCancelaUnPedidoEnPreparacion() {
        when(autenticado.obtenerId()).thenReturn(10L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.EN_PREPARACION, 7L, 1L)));

        ConflictoException e = assertThrows(ConflictoException.class, () -> useCase.cancelar(50L));
        assertEquals("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse", e.getMessage());
        verify(pedidoPersistence, never()).guardar(any());
    }

    @Test
    void clienteNoPuedeCancelarElPedidoDeOtro() {
        when(autenticado.obtenerId()).thenReturn(99L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.PENDIENTE, null, 1L)));

        assertThrows(AccesoDenegadoException.class, () -> useCase.cancelar(50L));
    }

    // ----- HU 17 -----
    @Test
    void crearPedidoRegistraLaTrazabilidadComoPendiente() {
        clienteConRestauranteYPlato(plato(1L, true));

        useCase.crear(1L, List.of(new PedidoPlato(100L, 2)));

        verify(trazabilidadClient).registrarCambioEstado(argThat(c ->
                c.estadoAnterior() == null && c.estadoNuevo() == EstadoPedido.PENDIENTE
                        && c.idCliente().equals(10L) && c.idPropietario().equals(5L)));
    }

    @Test
    void asignarseRegistraElCambioConElEmpleado() {
        empleadoDelRestaurante(7L, 1L);
        when(pedidoPersistence.buscarPorId(50L)).thenReturn(Optional.of(pedido(EstadoPedido.PENDIENTE, null, 1L)));

        useCase.asignarse(50L);

        verify(trazabilidadClient).registrarCambioEstado(argThat(c ->
                c.estadoAnterior() == EstadoPedido.PENDIENTE && c.estadoNuevo() == EstadoPedido.EN_PREPARACION
                        && c.idEmpleado().equals(7L)));
    }

    @Test
    void siFallaTrazabilidadLaExcepcionSePropagaParaRevertirLaTransaccion() {
        clienteConRestauranteYPlato(plato(1L, true));
        doThrow(new ServicioExternoException("sin servicio")).when(trazabilidadClient).registrarCambioEstado(any());

        assertThrows(ServicioExternoException.class, () -> useCase.crear(1L, List.of(new PedidoPlato(100L, 1))));
    }
}
