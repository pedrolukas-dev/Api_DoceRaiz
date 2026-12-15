
package com.doceraiz.service;

import com.doceraiz.dto.categoria.CategoriaRequestDTO;
import com.doceraiz.dto.categoria.CategoriaResponseDTO;
import com.doceraiz.entity.CategoriaEntity;
import com.doceraiz.exception.RecursoNaoEncontradoException;
import com.doceraiz.exception.RegraNegocioException;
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

    public List<CategoriaResponseDTO> listarTodas() {
        return categoriaRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public CategoriaResponseDTO buscarPorId(Long id) {
        CategoriaEntity categoria = buscarEntidadePorId(id);
        return converterParaDTO(categoria);
    }

    @Transactional
    public CategoriaResponseDTO cadastrar(CategoriaRequestDTO dados) {

        String nome = dados.nome().trim();

        if (categoriaRepository.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioException(
                    "Já existe uma categoria com esse nome."
            );
        }

        CategoriaEntity categoria = CategoriaEntity.builder()
                .nome(nome)
                .descricao(dados.descricao())
                .build();

        CategoriaEntity categoriaSalva = categoriaRepository.save(categoria);

        return converterParaDTO(categoriaSalva);
    }

    @Transactional
    public CategoriaResponseDTO atualizar(
            Long id,
            CategoriaRequestDTO dados
    ) {

        CategoriaEntity categoria = buscarEntidadePorId(id);
        String nome = dados.nome().trim();

        categoriaRepository.findByNomeIgnoreCase(nome)
                .filter(encontrada -> !encontrada.getId().equals(id))
                .ifPresent(encontrada -> {
                    throw new RegraNegocioException(
                            "Já existe uma categoria com esse nome."
                    );
                });

        categoria.setNome(nome);
        categoria.setDescricao(dados.descricao());

        CategoriaEntity categoriaAtualizada =
                categoriaRepository.save(categoria);

        return converterParaDTO(categoriaAtualizada);
    }

    @Transactional
    public void excluir(Long id) {
        CategoriaEntity categoria = buscarEntidadePorId(id);
        categoriaRepository.delete(categoria);
    }

    private CategoriaEntity buscarEntidadePorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada."
                ));
    }

    private CategoriaResponseDTO converterParaDTO(
            CategoriaEntity categoria
    ) {
        return new CategoriaResponseDTO(
                categoria.getId(),
                categoria.getNome(),
                categoria.getDescricao()
        );
    }
}
