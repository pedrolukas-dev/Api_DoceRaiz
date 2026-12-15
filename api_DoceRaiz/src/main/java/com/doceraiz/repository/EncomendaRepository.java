
package com.doceraiz.repository;

import com.doceraiz.entity.EncomendaEntity;
import com.doceraiz.enums.StatusEncomenda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EncomendaRepository extends JpaRepository<EncomendaEntity, Long> {

    List<EncomendaEntity> findByClienteId(Long clienteId);

    List<EncomendaEntity> findByStatus(StatusEncomenda status);

    List<EncomendaEntity> findByClienteIdAndStatus(
            Long clienteId,
            StatusEncomenda status
    );

    long countByStatus(StatusEncomenda status);
}
