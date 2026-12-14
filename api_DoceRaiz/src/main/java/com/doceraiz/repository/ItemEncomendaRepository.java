
package com.doceraiz.repository;

import com.doceraiz.entity.ItemEncomendaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemEncomendaRepository extends JpaRepository<ItemEncomendaEntity, Long> {

    List<ItemEncomendaEntity> findByEncomendaId(Long encomendaId);

    List<ItemEncomendaEntity> findByProdutoId(Long produtoId);
}
