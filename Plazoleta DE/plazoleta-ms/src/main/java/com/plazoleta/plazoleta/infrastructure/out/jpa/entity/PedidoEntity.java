package com.plazoleta.plazoleta.infrastructure.out.jpa.entity;

import com.plazoleta.plazoleta.domain.model.EstadoPedido;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class PedidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_cliente", nullable = false)
    private Long idCliente;

    @Column(name = "id_restaurante", nullable = false)
    private Long idRestaurante;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    @Column(name = "id_chef")
    private Long idChef;

    @Column(length = 6)
    private String pin;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "pedidos_platos", joinColumns = @JoinColumn(name = "id_pedido"))
    private List<PedidoPlatoEmbeddable> platos = new ArrayList<>();

    public PedidoEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getIdCliente() { return idCliente; }
    public void setIdCliente(Long idCliente) { this.idCliente = idCliente; }
    public Long getIdRestaurante() { return idRestaurante; }
    public void setIdRestaurante(Long idRestaurante) { this.idRestaurante = idRestaurante; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public Long getIdChef() { return idChef; }
    public void setIdChef(Long idChef) { this.idChef = idChef; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    public List<PedidoPlatoEmbeddable> getPlatos() { return platos; }
    public void setPlatos(List<PedidoPlatoEmbeddable> platos) { this.platos = platos; }
}
