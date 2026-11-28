package com.plazoleta.plazoleta.infrastructure.out.jpa.adapter;

import com.plazoleta.plazoleta.domain.model.PageResult;
import com.plazoleta.plazoleta.domain.model.Restaurante;
import com.plazoleta.plazoleta.domain.spi.RestaurantePersistencePort;
import com.plazoleta.plazoleta.infrastructure.out.jpa.entity.RestauranteEntity;
import com.plazoleta.plazoleta.infrastructure.out.jpa.repository.RestauranteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RestauranteJpaAdapter implements RestaurantePersistencePort {

    private final RestauranteRepository repository;

    public RestauranteJpaAdapter(RestauranteRepository repository) {
        this.repository = repository;
    }

    @Override
    public Restaurante guardar(Restaurante restaurante) {
        return toDomain(repository.save(toEntity(restaurante)));
    }

    @Override
    public Optional<Restaurante> buscarPorId(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existePorNit(String nit) {
        return repository.existsByNit(nit);
    }

    @Override
    public PageResult<Restaurante> listar(int pagina, int tamanio) {
        Page<RestauranteEntity> page = repository.findAll(PageRequest.of(pagina, tamanio, Sort.by("nombre").ascending()));
        return new PageResult<>(page.getContent().stream().map(this::toDomain).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private RestauranteEntity toEntity(Restaurante r) {
        RestauranteEntity e = new RestauranteEntity();
        e.setId(r.getId());
        e.setNombre(r.getNombre());
        e.setNit(r.getNit());
        e.setDireccion(r.getDireccion());
        e.setTelefono(r.getTelefono());
        e.setUrlLogo(r.getUrlLogo());
        e.setIdPropietario(r.getIdPropietario());
        return e;
    }

    private Restaurante toDomain(RestauranteEntity e) {
        return new Restaurante(e.getId(), e.getNombre(), e.getNit(), e.getDireccion(), e.getTelefono(),
                e.getUrlLogo(), e.getIdPropietario());
    }
}
