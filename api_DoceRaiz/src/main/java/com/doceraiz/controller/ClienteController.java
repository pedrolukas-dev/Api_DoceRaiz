
package com.doceraiz.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/clientes")
public class ClienteController {

    @GetMapping
    public void listarClientes() {
    }

    @GetMapping("/{id}")
    public void buscarCliente(@PathVariable Long id) {
    }

    @GetMapping("/me")
    public void buscarMeuCadastro() {
    }

    @PutMapping("/me")
    public void atualizarMeuCadastro() {
    }
}
