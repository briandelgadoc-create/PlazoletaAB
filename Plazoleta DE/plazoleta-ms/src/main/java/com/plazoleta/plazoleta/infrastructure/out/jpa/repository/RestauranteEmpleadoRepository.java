package com.plazoleta.plazoleta.infrastructure.out.jpa.repository;

import com.plazoleta.plazoleta.infrastructure.out.jpa.entity.RestauranteEmpleadoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RestauranteEmpleadoRepository extends JpaRepository<RestauranteEmpleadoEntity, Long> {
    Optional<RestauranteEmpleadoEntity> findByIdEmpleado(Long idEmpleado);
}
