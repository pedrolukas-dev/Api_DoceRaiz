package com.doceraiz.repository;

import com.doceraiz.entity.HistoricoEncomendaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoricoEncomendaRepository extends JpaRepository<HistoricoEncomendaEntity, Long> {

    List<HistoricoEncomendaEntity> findByEncomendaIdOrderByDataAlteracaoDesc(Long encomendaId);
}