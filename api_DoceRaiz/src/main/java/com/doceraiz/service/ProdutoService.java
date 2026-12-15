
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
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProdutoService {

    private static final Logger log = LoggerFactory.getLogger(ProdutoService.class);

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProdutoImagemStorageService armazenamento;

    public ProdutoService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository,
            ProdutoImagemStorageService armazenamento
    ) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.armazenamento = armazenamento;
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
        String imagemAntiga = produto.getImagem();
        produto.setImagem(dados.imagem());
        produto.setCategoria(categoria);

        if (dados.disponivel() != null) {
            produto.setDisponivel(dados.disponivel());
        }

        ProdutoEntity produtoAtualizado =
                produtoRepository.save(produto);

        agendarExclusaoAposCommit(imagemAntiga);

        return converterParaDTO(produtoAtualizado);
    }

    @Transactional
    public ProdutoResponseDTO atualizarImagem(Long id, MultipartFile arquivo) throws java.io.IOException {
        ProdutoEntity produto = buscarEntidadePorId(id);
        String imagemAntiga = produto.getImagem();
        String novaImagem = armazenamento.armazenar(arquivo);
        produto.setImagem(novaImagem);
        try {
            ProdutoEntity atualizado = produtoRepository.save(produto);
            agendarLimpezaUpload(imagemAntiga, novaImagem);
            return converterParaDTO(atualizado);
        } catch (RuntimeException ex) {
            armazenamento.excluirSeGerenciada(novaImagem);
            throw ex;
        }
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
        agendarExclusaoAposCommit(produto.getImagem());
    }

    private void agendarExclusaoAposCommit(String imagemAntiga) {
        if (imagemAntiga == null || !TransactionSynchronizationManager.isSynchronizationActive()) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED || imagemAntiga == null) return;
                try {
                    armazenamento.excluirSeGerenciada(imagemAntiga);
                } catch (java.io.IOException ex) {
                    log.warn("Não foi possível limpar imagem de produto após a transação.", ex);
                }
            }
        });
    }

    private void agendarLimpezaUpload(String imagemAntiga, String novaImagem) {
        if (java.util.Objects.equals(imagemAntiga, novaImagem)) return;
        if (!TransactionSynchronizationManager.isSynchronizationActive()) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                String referencia = status == STATUS_COMMITTED ? imagemAntiga : novaImagem;
                if (referencia == null) return;
                try {
                    armazenamento.excluirSeGerenciada(referencia);
                } catch (java.io.IOException ex) {
                    log.warn("Não foi possível limpar imagem de produto após a transação.", ex);
                }
            }
        });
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
