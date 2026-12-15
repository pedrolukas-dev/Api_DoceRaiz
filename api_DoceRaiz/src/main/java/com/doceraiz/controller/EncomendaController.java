
package com.doceraiz.controller;

import com.doceraiz.dto.encomenda.EncomendaRequestDTO;
import com.doceraiz.dto.encomenda.EncomendaResponseDTO;
import com.doceraiz.dto.encomenda.HistoricoEncomendaResponseDTO;
import com.doceraiz.entity.UsuarioEntity;
import com.doceraiz.enums.StatusEncomenda;
import com.doceraiz.exception.RecursoNaoEncontradoException;
import com.doceraiz.repository.UsuarioRepository;
import com.doceraiz.service.EncomendaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/encomendas")
public class EncomendaController {

    private final EncomendaService encomendaService;
    private final UsuarioRepository usuarioRepository;

    public EncomendaController(
            EncomendaService encomendaService,
            UsuarioRepository usuarioRepository
    ) {
        this.encomendaService = encomendaService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    public ResponseEntity<EncomendaResponseDTO> criarEncomenda(
            @Valid @RequestBody EncomendaRequestDTO dados,
            @RequestParam Long usuarioResponsavelId
    ) {

        UsuarioEntity usuario = buscarUsuarioResponsavel(usuarioResponsavelId);

        EncomendaResponseDTO resposta =
                encomendaService.cadastrar(dados, usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }

    @GetMapping
    public ResponseEntity<List<EncomendaResponseDTO>> listarEncomendas(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) StatusEncomenda status
    ) {

        if (clienteId != null) {
            return ResponseEntity.ok(
                    encomendaService.listarPorCliente(clienteId)
            );
        }

        if (status != null) {
            return ResponseEntity.ok(
                    encomendaService.listarPorStatus(status)
            );
        }

        return ResponseEntity.ok(encomendaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EncomendaResponseDTO> buscarEncomenda(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                encomendaService.buscarPorId(id)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EncomendaResponseDTO> atualizarStatus(
            @PathVariable Long id,
            @RequestParam StatusEncomenda novoStatus,
            @RequestParam Long usuarioResponsavelId
    ) {

        UsuarioEntity usuario = buscarUsuarioResponsavel(usuarioResponsavelId);

        return ResponseEntity.ok(
                encomendaService.atualizarStatus(
                        id,
                        novoStatus,
                        usuario
                )
        );
    }

    @GetMapping("/{id}/historico")
    public ResponseEntity<List<HistoricoEncomendaResponseDTO>> consultarHistorico(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                encomendaService.consultarHistorico(id)
        );
    }

    private UsuarioEntity buscarUsuarioResponsavel(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuário responsável não encontrado."
                ));
    }
}
