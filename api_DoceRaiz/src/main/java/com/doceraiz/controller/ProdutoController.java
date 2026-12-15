
package com.doceraiz.controller;

import com.doceraiz.dto.produto.ProdutoRequestDTO;
import com.doceraiz.dto.produto.ProdutoResponseDTO;
import com.doceraiz.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
            @RequestParam(defaultValue = "false") boolean apenasDisponiveis
    ) {

        if (nome != null && !nome.isBlank()) {
            return ResponseEntity.ok(
                    produtoService.buscarPorNome(nome)
            );
        }

        if (categoriaId != null) {
            return ResponseEntity.ok(
                    produtoService.listarPorCategoria(categoriaId)
            );
        }

        if (apenasDisponiveis) {
            return ResponseEntity.ok(
                    produtoService.listarDisponiveis()
            );
        }

        return ResponseEntity.ok(
                produtoService.listarTodos()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> buscarProduto(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                produtoService.buscarPorId(id)
        );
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
