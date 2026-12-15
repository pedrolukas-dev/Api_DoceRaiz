
package com.doceraiz.controller;

import com.doceraiz.dto.produto.ProdutoRequestDTO;
import com.doceraiz.dto.produto.ProdutoResponseDTO;
import com.doceraiz.service.ProdutoService;
import com.doceraiz.entity.UsuarioEntity;
import com.doceraiz.enums.PerfilUsuario;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.doceraiz.exception.RecursoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping
    public ResponseEntity<List<ProdutoResponseDTO>> listarProdutos(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(defaultValue = "false") boolean apenasDisponiveis,
            @AuthenticationPrincipal UsuarioEntity usuario
    ) {

        boolean administrador = usuario != null && usuario.getPerfil() == PerfilUsuario.ADMIN;

        if (nome != null && !nome.isBlank()) {
            return ResponseEntity.ok(
                    administrador ? produtoService.buscarPorNome(nome) : produtoService.buscarDisponiveisPorNome(nome)
            );
        }

        if (categoriaId != null) {
            return ResponseEntity.ok(
                    administrador ? produtoService.listarPorCategoria(categoriaId) : produtoService.listarDisponiveisPorCategoria(categoriaId)
            );
        }

        if (apenasDisponiveis) {
            return ResponseEntity.ok(
                    produtoService.listarDisponiveis()
            );
        }

        if (!administrador) {
            return ResponseEntity.ok(produtoService.listarDisponiveis());
        }

        return ResponseEntity.ok(
                produtoService.listarTodos()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> buscarProduto(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioEntity usuario
    ) {
        ProdutoResponseDTO produto = produtoService.buscarPorId(id);
        if ((usuario == null || usuario.getPerfil() != PerfilUsuario.ADMIN)
                && !Boolean.TRUE.equals(produto.disponivel())) {
            throw new RecursoNaoEncontradoException("Produto não encontrado.");
        }
        return ResponseEntity.ok(produto);
    }

    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> cadastrarProduto(
            @Valid @RequestBody ProdutoRequestDTO dados
    ) {

        ProdutoResponseDTO resposta = produtoService.cadastrar(dados);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizarProduto(
            @PathVariable Long id,
            @Valid @RequestBody ProdutoRequestDTO dados
    ) {
        return ResponseEntity.ok(
                produtoService.atualizar(id, dados)
        );
    }

    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProdutoResponseDTO> enviarImagem(
            @PathVariable Long id,
            @RequestPart("arquivo") MultipartFile arquivo) throws java.io.IOException {
        return ResponseEntity.ok(produtoService.atualizarImagem(id, arquivo));
    }

    @PatchMapping("/{id}/disponibilidade")
    public ResponseEntity<ProdutoResponseDTO> alterarDisponibilidade(
            @PathVariable Long id,
            @RequestParam boolean disponivel
    ) {
        return ResponseEntity.ok(
                produtoService.alterarDisponibilidade(id, disponivel)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirProduto(
            @PathVariable Long id
    ) {
        produtoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
