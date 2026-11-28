package com.plazoleta.plazoleta.infrastructure.out.jpa.adapter;

import com.plazoleta.plazoleta.domain.model.EstadoPedido;
import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Pedido;
import com.plazoleta.plazoleta.domain.model.PedidoPlato;
import com.plazoleta.plazoleta.domain.spi.PedidoPersistencePort;
import com.plazoleta.plazoleta.infrastructure.out.jpa.entity.PedidoEntity;
import com.plazoleta.plazoleta.infrastructure.out.jpa.entity.PedidoPlatoEmbeddable;
import com.plazoleta.plazoleta.infrastructure.out.jpa.repository.PedidoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class PedidoJpaAdapter implements PedidoPersistencePort {

    private static final List<EstadoPedido> ESTADOS_EN_CURSO =
            List.of(EstadoPedido.PENDIENTE, EstadoPedido.EN_PREPARACION, EstadoPedido.LISTO);

    private final PedidoRepository repository;

    public PedidoJpaAdapter(PedidoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Pedido guardar(Pedido pedido) {
        return toDomain(repository.save(toEntity(pedido)));
    }

    @Override
    public Optional<Pedido> buscarPorId(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean clienteTienePedidoEnCurso(Long idCliente) {
        return repository.existsByIdClienteAndEstadoIn(idCliente, ESTADOS_EN_CURSO);
    }

    @Override
    public PageResult<Pedido> listarPorRestauranteYEstado(Long idRestaurante, EstadoPedido estado, int pagina,
                                                          int tamanio) {
        Page<PedidoEntity> page = repository.findByIdRestauranteAndEstado(idRestaurante, estado,
                PageRequest.of(pagina, tamanio, Sort.by("fecha").ascending()));
        return new PageResult<>(page.getContent().stream().map(this::toDomain).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private PedidoEntity toEntity(Pedido p) {
        PedidoEntity e = new PedidoEntity();
        e.setId(p.getId());
        e.setIdCliente(p.getIdCliente());
        e.setIdRestaurante(p.getIdRestaurante());
        e.setFecha(p.getFecha());
        e.setEstado(p.getEstado());
        e.setIdChef(p.getIdChef());
        e.setPin(p.getPin());
        List<PedidoPlatoEmbeddable> platos = new ArrayList<>();
        p.getPlatos().forEach(i -> platos.add(new PedidoPlatoEmbeddable(i.getIdPlato(), i.getCantidad())));
        e.setPlatos(platos);
        return e;
    }

    private Pedido toDomain(PedidoEntity e) {
        List<PedidoPlato> platos = e.getPlatos().stream()
                .map(i -> new PedidoPlato(i.getIdPlato(), i.getCantidad())).toList();
        return new Pedido(e.getId(), e.getIdCliente(), e.getIdRestaurante(), e.getFecha(), e.getEstado(),
                e.getIdChef(), e.getPin(), platos);
    }
}
