package com.plazoleta.plazoleta.domain.model;

import com.plazoleta.plazoleta.domain.exception.AccesoDenegadoException;
import com.plazoleta.plazoleta.domain.exception.ConflictoException;
import com.plazoleta.plazoleta.domain.exception.DatosInvalidosException;

import java.time.LocalDateTime;
import java.util.List;

public class Pedido {

    private final Long id;
    private final Long idCliente;
    private final Long idRestaurante;
    private final LocalDateTime fecha;
    private final List<PedidoPlato> platos;
    private EstadoPedido estado;
    private Long idChef;
    private String pin;

    public Pedido(Long id, Long idCliente, Long idRestaurante, LocalDateTime fecha, EstadoPedido estado, Long idChef,
                  String pin, List<PedidoPlato> platos) {
        if (idCliente == null) {
            throw new DatosInvalidosException("El cliente es obligatorio");
        }
        if (idRestaurante == null) {
            throw new DatosInvalidosException("El restaurante es obligatorio");
        }
        if (platos == null || platos.isEmpty()) {
            throw new DatosInvalidosException("El pedido debe incluir al menos un plato");
        }
        long distintos = platos.stream().map(PedidoPlato::getIdPlato).distinct().count();
        if (distintos != platos.size()) {
            throw new DatosInvalidosException("No repitas platos en el pedido: usa la cantidad");
        }
        this.id = id;
        this.idCliente = idCliente;
        this.idRestaurante = idRestaurante;
        this.fecha = fecha;
        this.estado = estado;
        this.idChef = idChef;
        this.pin = pin;
        this.platos = List.copyOf(platos);
    }

    /** HU 13: el empleado se asigna al pedido y este pasa a EN_PREPARACION. */
    public void asignarChef(Long idEmpleado) {
        if (estado != EstadoPedido.PENDIENTE) {
            throw new ConflictoException("Solo se puede asignar un pedido en estado PENDIENTE (estado actual: " + estado + ")");
        }
        this.idChef = idEmpleado;
        this.estado = EstadoPedido.EN_PREPARACION;
    }

    /** HU 14: solo el empleado asignado puede marcar el pedido como LISTO; se guarda el PIN de entrega. */
    public void marcarListo(Long idEmpleado, String pin) {
        if (estado != EstadoPedido.EN_PREPARACION) {
            throw new ConflictoException("Solo se puede marcar como LISTO un pedido EN_PREPARACION (estado actual: " + estado + ")");
        }
        if (!idEmpleado.equals(idChef)) {
            throw new AccesoDenegadoException("Solo el empleado asignado al pedido puede marcarlo como listo");
        }
        this.pin = pin;
        this.estado = EstadoPedido.LISTO;
    }

    /** HU 15: solo un pedido LISTO se entrega y solo con el PIN que se envió al cliente. */
    public void entregar(String pinIngresado) {
        if (estado != EstadoPedido.LISTO) {
            throw new ConflictoException("Solo se puede entregar un pedido en estado LISTO (estado actual: " + estado + ")");
        }
        if (pinIngresado == null || pinIngresado.isBlank() || !pinIngresado.equals(pin)) {
            throw new DatosInvalidosException("El PIN de seguridad es incorrecto");
        }
        this.estado = EstadoPedido.ENTREGADO;
    }

    /** HU 16: el cliente solo puede cancelar su propio pedido y solo mientras esté PENDIENTE. */
    public void cancelar(Long idClienteSolicitante) {
        if (!idCliente.equals(idClienteSolicitante)) {
            throw new AccesoDenegadoException("Solo puedes cancelar tus propios pedidos");
        }
        if (estado != EstadoPedido.PENDIENTE) {
            throw new ConflictoException("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse");
        }
        this.estado = EstadoPedido.CANCELADO;
    }

    public Long getId() { return id; }
    public Long getIdCliente() { return idCliente; }
    public Long getIdRestaurante() { return idRestaurante; }
    public LocalDateTime getFecha() { return fecha; }
    public List<PedidoPlato> getPlatos() { return platos; }
    public EstadoPedido getEstado() { return estado; }
    public Long getIdChef() { return idChef; }
    public String getPin() { return pin; }
}
