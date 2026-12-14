
package com.doceraiz.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/encomendas")
public class EncomendaController {

    @PostMapping
    public void criarEncomenda() {
    }

    @GetMapping
    public void listarEncomendas() {
    }

    @GetMapping("/{id}")
    public void buscarEncomenda(@PathVariable Long id) {
    }

    @PatchMapping("/{id}/status")
    public void atualizarStatus(@PathVariable Long id) {
    }

    @GetMapping("/{id}/historico")
    public void consultarHistorico(@PathVariable Long id) {
    }
}
