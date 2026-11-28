package com.plazoleta.plazoleta.infrastructure.out.jpa.adapter;

import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Plato;
import com.plazoleta.plazoleta.domain.spi.PlatoPersistencePort;
import com.plazoleta.plazoleta.infrastructure.out.jpa.entity.PlatoEntity;
import com.plazoleta.plazoleta.infrastructure.out.jpa.repository.PlatoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PlatoJpaAdapter implements PlatoPersistencePort {

    private final PlatoRepository repository;

    public PlatoJpaAdapter(PlatoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Plato guardar(Plato plato) {
        return toDomain(repository.save(toEntity(plato)));
    }

    @Override
    public Optional<Plato> buscarPorId(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public PageResult<Plato> listarActivosPorRestaurante(Long idRestaurante, Long idCategoria, int pagina, int tamanio) {
        Pageable pageable = PageRequest.of(pagina, tamanio, Sort.by("nombre").ascending());
        Page<PlatoEntity> page = idCategoria == null
                ? repository.findByIdRestauranteAndActivoTrue(idRestaurante, pageable)
                : repository.findByIdRestauranteAndIdCategoriaAndActivoTrue(idRestaurante, idCategoria, pageable);
        return new PageResult<>(page.getContent().stream().map(this::toDomain).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private PlatoEntity toEntity(Plato p) {
        PlatoEntity e = new PlatoEntity();
        e.setId(p.getId());
        e.setNombre(p.getNombre());
        e.setPrecio(p.getPrecio());
        e.setDescripcion(p.getDescripcion());
        e.setUrlImagen(p.getUrlImagen());
        e.setIdCategoria(p.getIdCategoria());
        e.setIdRestaurante(p.getIdRestaurante());
        e.setActivo(p.isActivo());
        return e;
    }

    private Plato toDomain(PlatoEntity e) {
        return new Plato(e.getId(), e.getNombre(), e.getPrecio(), e.getDescripcion(), e.getUrlImagen(),
                e.getIdCategoria(), e.getIdRestaurante(), e.isActivo());
    }
}
