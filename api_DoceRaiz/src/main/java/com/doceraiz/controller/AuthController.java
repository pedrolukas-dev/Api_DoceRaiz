
package com.doceraiz.controller;

import com.doceraiz.dto.auth.AuthResponseDTO;
import com.doceraiz.dto.auth.CadastroRequestDTO;
import com.doceraiz.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<AuthResponseDTO> cadastrar(
            @Valid @RequestBody CadastroRequestDTO dados
    ) {
        AuthResponseDTO resposta = authService.cadastrar(dados);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }
}
