
package com.doceraiz.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {

    @GetMapping
    public void listarCategorias() {
    }

    @GetMapping("/{id}")
    public void buscarCategoria(@PathVariable Long id) {
    }

    @PostMapping
    public void cadastrarCategoria() {
    }

    @PutMapping("/{id}")
    public void atualizarCategoria(@PathVariable Long id) {
    }

    @DeleteMapping("/{id}")
    public void excluirCategoria(@PathVariable Long id) {
    }
}
