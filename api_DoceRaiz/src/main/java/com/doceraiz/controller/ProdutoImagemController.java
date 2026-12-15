package com.doceraiz.controller;

import com.doceraiz.service.ProdutoImagemStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.doceraiz.exception.RecursoNaoEncontradoException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.Duration;

@RestController
public class ProdutoImagemController {

    private final ProdutoImagemStorageService armazenamento;

    public ProdutoImagemController(ProdutoImagemStorageService armazenamento) {
        this.armazenamento = armazenamento;
    }

    @GetMapping("/uploads/produtos/{nome}")
    public ResponseEntity<Resource> buscarImagem(@PathVariable String nome) {
        Resource imagem;
        try {
            imagem = armazenamento.carregar(nome);
        } catch (IOException ex) {
            throw new RecursoNaoEncontradoException("Imagem não encontrada.");
        }
        return ResponseEntity.ok()
                .contentType(armazenamento.mediaType(nome))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                .header("X-Content-Type-Options", "nosniff")
                .body(imagem);
    }
}
