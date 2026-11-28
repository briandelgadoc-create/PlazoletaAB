package com.plazoleta.usuarios.infrastructure.out.jpa.adapter;

import com.plazoleta.usuarios.domain.model.NombreRol;
import com.plazoleta.usuarios.domain.model.Rol;
import com.plazoleta.usuarios.domain.spi.RolPersistencePort;
import com.plazoleta.usuarios.infrastructure.out.jpa.repository.RolRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RolJpaAdapter implements RolPersistencePort {

    private final RolRepository repository;

    public RolJpaAdapter(RolRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Rol> buscarPorNombre(NombreRol nombre) {
        return repository.findByNombre(nombre).map(e -> new Rol(e.getId(), e.getNombre()));
    }
}
