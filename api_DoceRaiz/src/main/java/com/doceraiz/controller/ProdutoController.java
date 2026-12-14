
package com.doceraiz.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/produtos")
public class ProdutoController {

    @GetMapping
    public void listarProdutos() {
    }

    @GetMapping("/{id}")
    public void buscarProduto(@PathVariable Long id) {
    }

    @PostMapping
    public void cadastrarProduto() {
    }

    @PutMapping("/{id}")
    public void atualizarProduto(@PathVariable Long id) {
    }

    @PatchMapping("/{id}/disponibilidade")
    public void alterarDisponibilidade(@PathVariable Long id) {
    }
}
