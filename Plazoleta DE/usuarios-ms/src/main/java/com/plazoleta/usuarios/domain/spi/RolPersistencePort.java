package com.plazoleta.usuarios.domain.spi;

import com.plazoleta.usuarios.domain.model.NombreRol;
import com.plazoleta.usuarios.domain.model.Rol;
import java.util.Optional;

public interface RolPersistencePort {
    Optional<Rol> buscarPorNombre(NombreRol nombre);
}
