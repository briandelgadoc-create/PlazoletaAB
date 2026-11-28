package com.plazoleta.plazoleta.domain;

import com.plazoleta.plazoleta.domain.exception.AccesoDenegadoException;
import com.plazoleta.plazoleta.domain.exception.ConflictoException;
import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;
import com.plazoleta.plazoleta.domain.model.EstadoPedido;
import com.plazoleta.plazoleta.domain.model.Paginacion;
import com.plazoleta.plazoleta.domain.model.Pedido;
import com.plazoleta.plazoleta.domain.model.PedidoPlato;
import com.plazoleta.plazoleta.domain.model.Plato;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModeloDominioTest {

    // ---------- Restaurante (HU 2) ----------
    private Restaurante restaurante(String nombre, String nit, String telefono) {
        return new Restaurante(null, nombre, nit, "Calle 1 # 2-3", telefono, "http://logo.png", 5L);
    }

    @Test
    void creaRestauranteValido() {
        assertEquals("Sabor Caribe", restaurante("Sabor Caribe", "900123456", "+573005698325").getNombre());
    }

    @Test
    void aceptaNombreConNumerosSiTieneLetras() {
        assertDoesNotThrow(() -> restaurante("Restaurante 24 horas", "900123456", "3005698325"));
    }

    @Test
    void rechazaNombreSoloNumeros() {
        assertThrows(DatosInvalidosException.class, () -> restaurante("12345", "900123456", "3005698325"));
    }

    @Test
    void rechazaNitNoNumerico() {
        assertThrows(DatosInvalidosException.class, () -> restaurante("Sabor", "90012A456", "3005698325"));
    }

    @Test
    void rechazaTelefonoInvalido() {
        assertThrows(DatosInvalidosException.class, () -> restaurante("Sabor", "900123456", "30056abc"));
        assertThrows(DatosInvalidosException.class, () -> restaurante("Sabor", "900123456", "+5730056983251234"));
    }

    // ---------- Plato (HU 3, 4, 7) ----------
    private Plato plato(Integer precio) {
        return new Plato(null, "Bandeja paisa", precio, "Plato típico", "http://img.png", 2L, 1L, true);
    }

    @Test
    void rechazaPrecioCeroNegativoONulo() {
        assertThrows(DatosInvalidosException.class, () -> plato(0));
        assertThrows(DatosInvalidosException.class, () -> plato(-5));
        assertThrows(DatosInvalidosException.class, () -> plato(null));
    }

    @Test
    void actualizaSoloPrecioYDescripcion() {
        Plato p = plato(20000);
        p.actualizar(25000, "Nueva descripción");
        assertEquals(25000, p.getPrecio());
        assertEquals("Nueva descripción", p.getDescripcion());
        assertEquals("Bandeja paisa", p.getNombre());
    }

    @Test
    void actualizarConPrecioInvalidoFalla() {
        assertThrows(DatosInvalidosException.class, () -> plato(20000).actualizar(0, "x"));
    }

    @Test
    void cambiaElEstadoDelPlato() {
        Plato p = plato(20000);
        p.cambiarEstado(false);
        assertFalse(p.isActivo());
    }

    // ---------- Pedido (HU 11, 13, 14) ----------
    private Pedido pedido(EstadoPedido estado, Long chef) {
        return new Pedido(1L, 10L, 1L, LocalDateTime.now(), estado, chef, null, List.of(new PedidoPlato(100L, 2)));
    }

    @Test
    void pedidoSinPlatosEsInvalido() {
        assertThrows(DatosInvalidosException.class,
                () -> new Pedido(null, 10L, 1L, LocalDateTime.now(), EstadoPedido.PENDIENTE, null, null, List.of()));
    }

    @Test
    void pedidoConCantidadCeroEsInvalido() {
        assertThrows(DatosInvalidosException.class, () -> new PedidoPlato(100L, 0));
    }

    @Test
    void pedidoConPlatosRepetidosEsInvalido() {
        assertThrows(DatosInvalidosException.class, () -> new Pedido(null, 10L, 1L, LocalDateTime.now(),
                EstadoPedido.PENDIENTE, null, null, List.of(new PedidoPlato(100L, 1), new PedidoPlato(100L, 2))));
    }

    @Test
    void asignarChefPasaAEnPreparacion() {
        Pedido p = pedido(EstadoPedido.PENDIENTE, null);
        p.asignarChef(7L);
        assertEquals(EstadoPedido.EN_PREPARACION, p.getEstado());
        assertEquals(7L, p.getIdChef());
    }

    @Test
    void noSePuedeAsignarUnPedidoQueNoEstaPendiente() {
        assertThrows(ConflictoException.class, () -> pedido(EstadoPedido.EN_PREPARACION, 7L).asignarChef(8L));
    }

    @Test
    void marcarListoGuardaElPin() {
        Pedido p = pedido(EstadoPedido.EN_PREPARACION, 7L);
        p.marcarListo(7L, "123456");
        assertEquals(EstadoPedido.LISTO, p.getEstado());
        assertEquals("123456", p.getPin());
    }

    @Test
    void noSePuedeMarcarListoUnPedidoPendiente() {
        assertThrows(ConflictoException.class, () -> pedido(EstadoPedido.PENDIENTE, null).marcarListo(7L, "123456"));
    }

    @Test
    void soloElEmpleadoAsignadoPuedeMarcarListo() {
        assertThrows(AccesoDenegadoException.class,
                () -> pedido(EstadoPedido.EN_PREPARACION, 7L).marcarListo(99L, "123456"));
    }

    // ---------- Paginación ----------
    @Test
    void validaLosParametrosDePaginacion() {
        assertDoesNotThrow(() -> Paginacion.validar(0, 10));
        assertThrows(DatosInvalidosException.class, () -> Paginacion.validar(-1, 10));
        assertThrows(DatosInvalidosException.class, () -> Paginacion.validar(0, 0));
        assertThrows(DatosInvalidosException.class, () -> Paginacion.validar(0, 101));
    }

    // ---------- Pedido (HU 15 y 16) ----------
    private Pedido pedidoConPin(EstadoPedido estado, String pin) {
        return new Pedido(1L, 10L, 1L, LocalDateTime.now(), estado, 7L, pin, List.of(new PedidoPlato(100L, 2)));
    }

    @Test
    void entregarConPinCorrectoPasaAEntregado() {
        Pedido p = pedidoConPin(EstadoPedido.LISTO, "123456");
        p.entregar("123456");
        assertEquals(EstadoPedido.ENTREGADO, p.getEstado());
    }

    @Test
    void entregarConPinIncorrectoLanzaExcepcionYNoCambiaElEstado() {
        Pedido p = pedidoConPin(EstadoPedido.LISTO, "123456");
        assertThrows(DatosInvalidosException.class, () -> p.entregar("654321"));
        assertThrows(DatosInvalidosException.class, () -> p.entregar(null));
        assertEquals(EstadoPedido.LISTO, p.getEstado());
    }

    @Test
    void soloSeEntregaUnPedidoListo() {
        assertThrows(ConflictoException.class, () -> pedidoConPin(EstadoPedido.EN_PREPARACION, null).entregar("123456"));
        assertThrows(ConflictoException.class, () -> pedidoConPin(EstadoPedido.ENTREGADO, "123456").entregar("123456"));
    }

    @Test
    void cancelarUnPedidoPendientePasaACancelado() {
        Pedido p = pedido(EstadoPedido.PENDIENTE, null);
        p.cancelar(10L);
        assertEquals(EstadoPedido.CANCELADO, p.getEstado());
    }

    @Test
    void noSeCancelaUnPedidoQueYaNoEstaPendiente() {
        ConflictoException e = assertThrows(ConflictoException.class,
                () -> pedido(EstadoPedido.EN_PREPARACION, 7L).cancelar(10L));
        assertEquals("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse", e.getMessage());
    }

    @Test
    void soloElDuenioDelPedidoPuedeCancelarlo() {
        assertThrows(AccesoDenegadoException.class, () -> pedido(EstadoPedido.PENDIENTE, null).cancelar(99L));
    }
}
