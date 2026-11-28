package com.plazoleta.trazabilidad.domain.usecase;

import com.plazoleta.trazabilidad.domain.exception.AccesoDenegadoException;
import com.plazoleta.trazabilidad.domain.exception.DomainException;
import com.plazoleta.trazabilidad.domain.exception.TrazabilidadNoEncontradaException;
import com.plazoleta.trazabilidad.domain.model.EficienciaRestaurante;
import com.plazoleta.trazabilidad.domain.model.EstadoPedido;
import com.plazoleta.trazabilidad.domain.model.LogPedido;
import com.plazoleta.trazabilidad.domain.model.RankingEmpleado;
import com.plazoleta.trazabilidad.domain.spi.ILogPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrazabilidadUseCaseTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 11, 20, 12, 0, 0);

    @Mock private ILogPersistencePort persistencePort;
    @InjectMocks private TrazabilidadUseCase useCase;

    private LogPedido log(Long pedido, Long cliente, Long empleado, EstadoPedido anterior,
                          EstadoPedido nuevo, int minutos) {
        return new LogPedido(null, pedido, cliente, 1L, empleado, anterior, nuevo, BASE.plusMinutes(minutos));
    }

    // ---------- registrar ----------
    @Test
    void registrar_ok_asignaFechaYGuarda() {
        LogPedido entrada = new LogPedido(null, 10L, 5L, 1L, null, null, EstadoPedido.PENDIENTE, null);
        when(persistencePort.guardar(any(LogPedido.class))).thenAnswer(inv -> inv.getArgument(0));

        LogPedido resultado = useCase.registrarCambioEstado(entrada);

        assertNotNull(resultado.getFecha());
        verify(persistencePort).guardar(entrada);
    }

    @Test
    void registrar_sinEstadoNuevo_lanzaExcepcion() {
        LogPedido entrada = new LogPedido(null, 10L, 5L, 1L, null, null, null, null);
        assertThrows(DomainException.class, () -> useCase.registrarCambioEstado(entrada));
        verify(persistencePort, never()).guardar(any());
    }

    @Test
    void registrar_sinIdPedido_lanzaExcepcion() {
        LogPedido entrada = new LogPedido(null, null, 5L, 1L, null, null, EstadoPedido.PENDIENTE, null);
        assertThrows(DomainException.class, () -> useCase.registrarCambioEstado(entrada));
    }

    // ---------- HU17: consultar ----------
    @Test
    void consultar_pedidoDelCliente_devuelveLogs() {
        List<LogPedido> logs = List.of(log(10L, 5L, null, null, EstadoPedido.PENDIENTE, 0));
        when(persistencePort.buscarPorPedido(10L)).thenReturn(logs);

        assertEquals(1, useCase.consultarTrazabilidadPedido(10L, 5L).size());
    }

    @Test
    void consultar_pedidoDeOtroCliente_lanzaAccesoDenegado() {
        when(persistencePort.buscarPorPedido(10L))
                .thenReturn(List.of(log(10L, 5L, null, null, EstadoPedido.PENDIENTE, 0)));
        assertThrows(AccesoDenegadoException.class, () -> useCase.consultarTrazabilidadPedido(10L, 99L));
    }

    @Test
    void consultar_pedidoSinLogs_lanzaNoEncontrada() {
        when(persistencePort.buscarPorPedido(10L)).thenReturn(List.of());
        assertThrows(TrazabilidadNoEncontradaException.class, () -> useCase.consultarTrazabilidadPedido(10L, 5L));
    }

    @Test
    void consultar_sinIdCliente_lanzaExcepcion() {
        assertThrows(DomainException.class, () -> useCase.consultarTrazabilidadPedido(10L, null));
    }

    // ---------- HU18: eficiencia ----------
    @Test
    void eficiencia_calculaTiempoPorPedidoYRankingOrdenado() {
        // Pedido 1: empleado 100, 30 min.  Pedido 2: empleado 100, 20 min.  Pedido 3: empleado 200, 10 min.
        when(persistencePort.buscarPorRestaurante(1L)).thenReturn(List.of(
                log(1L, 5L, null, null, EstadoPedido.PENDIENTE, 0),
                log(1L, 5L, 100L, EstadoPedido.PENDIENTE, EstadoPedido.EN_PREPARACION, 5),
                log(1L, 5L, 100L, EstadoPedido.EN_PREPARACION, EstadoPedido.LISTO, 25),
                log(1L, 5L, 100L, EstadoPedido.LISTO, EstadoPedido.ENTREGADO, 30),

                log(2L, 6L, null, null, EstadoPedido.PENDIENTE, 40),
                log(2L, 6L, 100L, EstadoPedido.PENDIENTE, EstadoPedido.EN_PREPARACION, 42),
                log(2L, 6L, 100L, EstadoPedido.LISTO, EstadoPedido.ENTREGADO, 60),

                log(3L, 7L, null, null, EstadoPedido.PENDIENTE, 70),
                log(3L, 7L, 200L, EstadoPedido.PENDIENTE, EstadoPedido.EN_PREPARACION, 71),
                log(3L, 7L, 200L, EstadoPedido.LISTO, EstadoPedido.ENTREGADO, 80)));

        EficienciaRestaurante resultado = useCase.consultarEficiencia(1L);

        assertEquals(3, resultado.pedidos().size());
        assertEquals(30 * 60, resultado.pedidos().get(0).tiempoSegundos());
        assertEquals(20 * 60, resultado.pedidos().get(1).tiempoSegundos());

        List<RankingEmpleado> ranking = resultado.rankingEmpleados();
        assertEquals(2, ranking.size());
        assertEquals(200L, ranking.get(0).idEmpleado());          // 10 min de media: el más rápido
        assertEquals(10 * 60, ranking.get(0).tiempoMedioSegundos());
        assertEquals(100L, ranking.get(1).idEmpleado());          // (30 + 20) / 2 = 25 min
        assertEquals(25 * 60, ranking.get(1).tiempoMedioSegundos());
        assertEquals(2, ranking.get(1).pedidosEntregados());
    }

    @Test
    void eficiencia_ignoraPedidosNoEntregados() {
        when(persistencePort.buscarPorRestaurante(1L)).thenReturn(List.of(
                log(1L, 5L, null, null, EstadoPedido.PENDIENTE, 0),
                log(1L, 5L, 100L, EstadoPedido.PENDIENTE, EstadoPedido.EN_PREPARACION, 5),   // sigue en preparación
                log(2L, 6L, null, null, EstadoPedido.PENDIENTE, 10),
                log(2L, 6L, null, EstadoPedido.PENDIENTE, EstadoPedido.CANCELADO, 12)));      // cancelado

        EficienciaRestaurante resultado = useCase.consultarEficiencia(1L);

        assertTrue(resultado.pedidos().isEmpty());
        assertTrue(resultado.rankingEmpleados().isEmpty());
    }

    @Test
    void eficiencia_restauranteSinLogs_devuelveListasVacias() {
        when(persistencePort.buscarPorRestaurante(1L)).thenReturn(List.of());
        EficienciaRestaurante resultado = useCase.consultarEficiencia(1L);
        assertTrue(resultado.pedidos().isEmpty());
        assertTrue(resultado.rankingEmpleados().isEmpty());
    }

    // ---------- HU18: solo el propietario del restaurante ----------
    private LogPedido logDePropietario(Long propietario, Long pedido, EstadoPedido nuevo, int minutos) {
        LogPedido l = log(pedido, 5L, 7L, null, nuevo, minutos);
        l.setIdPropietario(propietario);
        return l;
    }

    @Test
    void eficiencia_propietarioDelRestaurante_recibeLosTiempos() {
        when(persistencePort.buscarPorRestaurante(1L)).thenReturn(List.of(
                logDePropietario(3L, 10L, EstadoPedido.PENDIENTE, 0),
                logDePropietario(3L, 10L, EstadoPedido.ENTREGADO, 20)));

        EficienciaRestaurante resultado = useCase.consultarEficiencia(1L, 3L);

        assertEquals(1, resultado.pedidos().size());
        assertEquals(1200L, resultado.pedidos().get(0).tiempoSegundos());
    }

    @Test
    void eficiencia_otroPropietario_lanzaAccesoDenegado() {
        when(persistencePort.buscarPorRestaurante(1L)).thenReturn(List.of(
                logDePropietario(3L, 10L, EstadoPedido.PENDIENTE, 0)));

        assertThrows(AccesoDenegadoException.class, () -> useCase.consultarEficiencia(1L, 99L));
    }

    @Test
    void eficiencia_sinPropietario_lanzaExcepcion() {
        assertThrows(DomainException.class, () -> useCase.consultarEficiencia(1L, null));
    }

    @Test
    void eficiencia_restauranteSinLogs_devuelveVacio() {
        when(persistencePort.buscarPorRestaurante(1L)).thenReturn(List.of());

        EficienciaRestaurante resultado = useCase.consultarEficiencia(1L, 3L);

        assertTrue(resultado.pedidos().isEmpty());
        assertTrue(resultado.rankingEmpleados().isEmpty());
    }
}
