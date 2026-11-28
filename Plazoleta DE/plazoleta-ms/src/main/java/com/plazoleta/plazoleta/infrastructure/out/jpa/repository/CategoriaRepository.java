package com.plazoleta.plazoleta.infrastructure.out.jpa.repository;

import com.plazoleta.plazoleta.infrastructure.out.jpa.entity.CategoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<CategoriaEntity, Long> {
}
