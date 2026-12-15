package com.doceraiz.repository;

import com.doceraiz.entity.ProdutoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProdutoRepository extends JpaRepository<ProdutoEntity, Long> {

    List<ProdutoEntity> findByDisponivelTrue();

    List<ProdutoEntity> findByCategoriaId(Long categoriaId);

    List<ProdutoEntity> findByNomeContainingIgnoreCase(String nome);

    List<ProdutoEntity> findByDisponivelTrueAndNomeContainingIgnoreCase(String nome);

    List<ProdutoEntity> findByDisponivelTrueAndCategoriaId(Long categoriaId);
}
