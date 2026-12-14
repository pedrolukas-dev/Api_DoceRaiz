
package com.doceraiz.repository;

import com.doceraiz.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {

    Optional<ClienteEntity> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioId(Long usuarioId);
}
