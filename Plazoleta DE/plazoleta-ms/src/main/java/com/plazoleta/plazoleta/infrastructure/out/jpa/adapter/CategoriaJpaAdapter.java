package com.plazoleta.plazoleta.infrastructure.out.jpa.adapter;

import com.plazoleta.plazoleta.domain.model.Categoria;
import com.plazoleta.plazoleta.domain.spi.CategoriaPersistencePort;
import com.plazoleta.plazoleta.infrastructure.out.jpa.entity.CategoriaEntity;
import com.plazoleta.plazoleta.infrastructure.out.jpa.repository.CategoriaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CategoriaJpaAdapter implements CategoriaPersistencePort {

    private final CategoriaRepository repository;

    public CategoriaJpaAdapter(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Categoria> buscarPorId(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Categoria> listar() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    private Categoria toDomain(CategoriaEntity e) {
        return new Categoria(e.getId(), e.getNombre(), e.getDescripcion());
    }
}
