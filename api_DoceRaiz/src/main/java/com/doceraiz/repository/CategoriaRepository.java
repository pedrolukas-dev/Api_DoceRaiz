
package com.doceraiz.repository;

import com.doceraiz.entity.CategoriaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<CategoriaEntity, Long> {

    Optional<CategoriaEntity> findByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCase(String nome);
}
