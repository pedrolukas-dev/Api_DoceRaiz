
package com.doceraiz.service;

import com.doceraiz.entity.ProdutoEntity;
import com.doceraiz.repository.CategoriaRepository;
import com.doceraiz.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public List<ProdutoEntity> listarTodos() {
        return produtoRepository.findAll();
    }

    public List<ProdutoEntity> listarDisponiveis() {
        return produtoRepository.findByDisponivelTrue();
    }

    public ProdutoEntity buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));
    }

    public List<ProdutoEntity> buscarPorNome(String nome) {
        return produtoRepository.findByNomeContainingIgnoreCase(nome);
    }

    public List<ProdutoEntity> listarPorCategoria(Long categoriaId) {
        return produtoRepository.findByCategoriaId(categoriaId);
    }

    @Transactional
    public ProdutoEntity cadastrar(ProdutoEntity produto) {

        if (produto.getPreco() == null || produto.getPreco().signum() <= 0) {
            throw new RuntimeException("O preço do produto deve ser maior que zero.");
        }

        if (produto.getCategoria() == null ||
                produto.getCategoria().getId() == null ||
                !categoriaRepository.existsById(produto.getCategoria().getId())) {
            throw new RuntimeException("Categoria não encontrada.");
        }

        return produtoRepository.save(produto);
    }

    @Transactional
    public ProdutoEntity atualizar(Long id, ProdutoEntity produtoAtualizado) {

        ProdutoEntity produto = buscarPorId(id);

        if (produtoAtualizado.getPreco() == null ||
                produtoAtualizado.getPreco().signum() <= 0) {
            throw new RuntimeException("O preço do produto deve ser maior que zero.");
        }

        if (produtoAtualizado.getCategoria() == null ||
                produtoAtualizado.getCategoria().getId() == null ||
                !categoriaRepository.existsById(produtoAtualizado.getCategoria().getId())) {
            throw new RuntimeException("Categoria não encontrada.");
        }

        produto.setNome(produtoAtualizado.getNome());
        produto.setDescricao(produtoAtualizado.getDescricao());
        produto.setPreco(produtoAtualizado.getPreco());
        produto.setImagem(produtoAtualizado.getImagem());
        produto.setDisponivel(produtoAtualizado.getDisponivel());
        produto.setCategoria(produtoAtualizado.getCategoria());

        return produtoRepository.save(produto);
    }

    @Transactional
    public ProdutoEntity alterarDisponibilidade(Long id, boolean disponivel) {

        ProdutoEntity produto = buscarPorId(id);
        produto.setDisponivel(disponivel);

        return produtoRepository.save(produto);
    }

    @Transactional
    public void excluir(Long id) {
        ProdutoEntity produto = buscarPorId(id);
        produtoRepository.delete(produto);
    }
}
