package com.doceraiz.service;

import com.doceraiz.entity.CategoriaEntity;
import com.doceraiz.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<CategoriaEntity> listarTodas() {
        return categoriaRepository.findAll();
    }

    public CategoriaEntity buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada."));
    }

    @Transactional
    public CategoriaEntity cadastrar(CategoriaEntity categoria) {

        if (categoriaRepository.existsByNomeIgnoreCase(categoria.getNome())) {
            throw new RuntimeException("Já existe uma categoria com esse nome.");
        }

        return categoriaRepository.save(categoria);
    }

    @Transactional
    public CategoriaEntity atualizar(Long id, CategoriaEntity categoriaAtualizada) {

        CategoriaEntity categoria = buscarPorId(id);

        categoriaRepository.findByNomeIgnoreCase(categoriaAtualizada.getNome())
                .filter(categoriaEncontrada -> !categoriaEncontrada.getId().equals(id))
                .ifPresent(categoriaEncontrada -> {
                    throw new RuntimeException("Já existe uma categoria com esse nome.");
                });

        categoria.setNome(categoriaAtualizada.getNome());
        categoria.setDescricao(categoriaAtualizada.getDescricao());

        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void excluir(Long id) {
        CategoriaEntity categoria = buscarPorId(id);
        categoriaRepository.delete(categoria);
    }
}