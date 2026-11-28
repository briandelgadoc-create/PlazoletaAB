package com.plazoleta.trazabilidad.domain.usecase;

import com.plazoleta.trazabilidad.domain.api.ITrazabilidadServicePort;
import com.plazoleta.trazabilidad.domain.exception.AccesoDenegadoException;
import com.plazoleta.trazabilidad.domain.exception.DomainException;
import com.plazoleta.trazabilidad.domain.exception.TrazabilidadNoEncontradaException;
import com.plazoleta.trazabilidad.domain.model.EficienciaRestaurante;
import com.plazoleta.trazabilidad.domain.model.EstadoPedido;
import com.plazoleta.trazabilidad.domain.model.LogPedido;
import com.plazoleta.trazabilidad.domain.model.RankingEmpleado;
import com.plazoleta.trazabilidad.domain.model.TiempoPedido;
import com.plazoleta.trazabilidad.domain.spi.ILogPersistencePort;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class TrazabilidadUseCase implements ITrazabilidadServicePort {

    private final ILogPersistencePort logPersistencePort;

    public TrazabilidadUseCase(ILogPersistencePort logPersistencePort) {
        this.logPersistencePort = logPersistencePort;
    }

    @Override
    public LogPedido registrarCambioEstado(LogPedido log) {
        if (log.getIdPedido() == null) throw new DomainException("El id del pedido es obligatorio");
        if (log.getIdCliente() == null) throw new DomainException("El id del cliente es obligatorio");
        if (log.getIdRestaurante() == null) throw new DomainException("El id del restaurante es obligatorio");
        if (log.getEstadoNuevo() == null) throw new DomainException("El estado nuevo es obligatorio");

        log.setFecha(LocalDateTime.now());
        return logPersistencePort.guardar(log);
    }

    @Override
    public List<LogPedido> consultarTrazabilidadPedido(Long idPedido, Long idCliente) {
        if (idCliente == null) throw new DomainException("El id del cliente es obligatorio");

        List<LogPedido> logs = logPersistencePort.buscarPorPedido(idPedido);
        if (logs.isEmpty()) {
            throw new TrazabilidadNoEncontradaException(idPedido);
        }
        if (!idCliente.equals(logs.get(0).getIdCliente())) {
            throw new AccesoDenegadoException("Solo puedes consultar la trazabilidad de tus propios pedidos");
        }
        return logs;
    }

    @Override
    public EficienciaRestaurante consultarEficiencia(Long idRestaurante, Long idPropietario) {
        if (idPropietario == null) throw new DomainException("El id del propietario es obligatorio");

        List<LogPedido> logs = logPersistencePort.buscarPorRestaurante(idRestaurante);
        boolean ajeno = logs.stream().anyMatch(l -> !idPropietario.equals(l.getIdPropietario()));
        if (ajeno) {
            throw new AccesoDenegadoException("Solo el propietario del restaurante puede consultar su eficiencia");
        }
        return calcularEficiencia(logs);
    }

    @Override
    public EficienciaRestaurante consultarEficiencia(Long idRestaurante) {
        return calcularEficiencia(logPersistencePort.buscarPorRestaurante(idRestaurante));
    }

    private EficienciaRestaurante calcularEficiencia(List<LogPedido> logs) {
        Map<Long, List<LogPedido>> porPedido = logs.stream()
                .collect(Collectors.groupingBy(LogPedido::getIdPedido, LinkedHashMap::new, Collectors.toList()));

        List<TiempoPedido> tiempos = new ArrayList<>();
        for (Map.Entry<Long, List<LogPedido>> entry : porPedido.entrySet()) {
            Optional<LogPedido> inicio = primerLog(entry.getValue(), EstadoPedido.PENDIENTE);
            Optional<LogPedido> fin = primerLog(entry.getValue(), EstadoPedido.ENTREGADO);
            if (inicio.isEmpty() || fin.isEmpty()) {
                continue; // pedido aún no terminado (o cancelado): no cuenta para la eficiencia
            }
            Long idEmpleado = primerLog(entry.getValue(), EstadoPedido.EN_PREPARACION)
                    .map(LogPedido::getIdEmpleado)
                    .orElse(fin.get().getIdEmpleado());
            long segundos = Duration.between(inicio.get().getFecha(), fin.get().getFecha()).getSeconds();
            tiempos.add(new TiempoPedido(entry.getKey(), idEmpleado, segundos));
        }

        List<RankingEmpleado> ranking = tiempos.stream()
                .filter(t -> t.idEmpleado() != null)
                .collect(Collectors.groupingBy(TiempoPedido::idEmpleado))
                .entrySet().stream()
                .map(e -> new RankingEmpleado(
                        e.getKey(),
                        e.getValue().stream().mapToLong(TiempoPedido::tiempoSegundos).average().orElse(0),
                        e.getValue().size()))
                .sorted(Comparator.comparingDouble(RankingEmpleado::tiempoMedioSegundos))
                .toList();

        return new EficienciaRestaurante(tiempos, ranking);
    }

    private Optional<LogPedido> primerLog(List<LogPedido> logs, EstadoPedido estado) {
        return logs.stream()
                .filter(l -> l.getEstadoNuevo() == estado)
                .min(Comparator.comparing(LogPedido::getFecha));
    }
}
