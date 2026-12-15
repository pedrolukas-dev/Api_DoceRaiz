
package com.doceraiz.service;

import com.doceraiz.dto.produto.ProdutoRequestDTO;
import com.doceraiz.dto.produto.ProdutoResponseDTO;
import com.doceraiz.entity.CategoriaEntity;
import com.doceraiz.entity.ProdutoEntity;
import com.doceraiz.exception.RecursoNaoEncontradoException;
import com.doceraiz.exception.RegraNegocioException;
import com.doceraiz.repository.CategoriaRepository;
import com.doceraiz.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProdutoService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository
    ) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarTodos() {
        return produtoRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarDisponiveis() {
        return produtoRepository.findByDisponivelTrue()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponseDTO buscarPorId(Long id) {
        return converterParaDTO(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> buscarPorNome(String nome) {
        return produtoRepository
                .findByNomeContainingIgnoreCase(nome)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> buscarDisponiveisPorNome(String nome) {
        return produtoRepository.findByDisponivelTrueAndNomeContainingIgnoreCase(nome)
                .stream().map(this::converterParaDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarDisponiveisPorCategoria(Long categoriaId) {
        if (!categoriaRepository.existsById(categoriaId)) {
            throw new RecursoNaoEncontradoException("Categoria não encontrada.");
        }
        return produtoRepository.findByDisponivelTrueAndCategoriaId(categoriaId)
                .stream().map(this::converterParaDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponseDTO> listarPorCategoria(Long categoriaId) {

        if (!categoriaRepository.existsById(categoriaId)) {
            throw new RecursoNaoEncontradoException(
                    "Categoria não encontrada."
            );
        }

        return produtoRepository.findByCategoriaId(categoriaId)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional
    public ProdutoResponseDTO cadastrar(ProdutoRequestDTO dados) {

        validarPreco(dados.preco());

        CategoriaEntity categoria = buscarCategoriaPorId(
                dados.categoriaId()
        );

        ProdutoEntity produto = ProdutoEntity.builder()
                .nome(dados.nome().trim())
                .descricao(dados.descricao())
                .preco(dados.preco())
                .imagem(dados.imagem())
                .disponivel(dados.disponivel())
                .categoria(categoria)
                .build();

        ProdutoEntity produtoSalvo = produtoRepository.save(produto);

        return converterParaDTO(produtoSalvo);
    }

    @Transactional
    public ProdutoResponseDTO atualizar(
            Long id,
            ProdutoRequestDTO dados
    ) {

        ProdutoEntity produto = buscarEntidadePorId(id);

        validarPreco(dados.preco());

        CategoriaEntity categoria = buscarCategoriaPorId(
                dados.categoriaId()
        );

        produto.setNome(dados.nome().trim());
        produto.setDescricao(dados.descricao());
        produto.setPreco(dados.preco());
        produto.setImagem(dados.imagem());
        produto.setCategoria(categoria);

        if (dados.disponivel() != null) {
            produto.setDisponivel(dados.disponivel());
        }

        ProdutoEntity produtoAtualizado =
                produtoRepository.save(produto);

        return converterParaDTO(produtoAtualizado);
    }

    @Transactional
    public ProdutoResponseDTO alterarDisponibilidade(
            Long id,
            boolean disponivel
    ) {

        ProdutoEntity produto = buscarEntidadePorId(id);
        produto.setDisponivel(disponivel);

        ProdutoEntity produtoAtualizado =
                produtoRepository.save(produto);

        return converterParaDTO(produtoAtualizado);
    }

    @Transactional
    public void excluir(Long id) {
        ProdutoEntity produto = buscarEntidadePorId(id);
        produtoRepository.delete(produto);
    }

    private ProdutoEntity buscarEntidadePorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado."
                ));
    }

    private CategoriaEntity buscarCategoriaPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada."
                ));
    }

    private void validarPreco(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException(
                    "O preço do produto deve ser maior que zero."
            );
        }
    }

    private ProdutoResponseDTO converterParaDTO(
            ProdutoEntity produto
    ) {
        return new ProdutoResponseDTO(
                produto.getId(),
                produto.getNome(),
                produto.getDescricao(),
                produto.getPreco(),
                produto.getImagem(),
                produto.getDisponivel(),
                produto.getCategoria().getId(),
                produto.getCategoria().getNome()
        );
    }
}
