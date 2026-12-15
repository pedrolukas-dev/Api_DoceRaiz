package com.doceraiz.controller;

import com.doceraiz.dto.encomenda.EncomendaRequestDTO;
import com.doceraiz.dto.encomenda.EncomendaResponseDTO;
import com.doceraiz.dto.encomenda.HistoricoEncomendaResponseDTO;
import com.doceraiz.entity.ClienteEntity;
import com.doceraiz.entity.UsuarioEntity;
import com.doceraiz.enums.PerfilUsuario;
import com.doceraiz.enums.StatusEncomenda;
import com.doceraiz.exception.RecursoNaoEncontradoException;
import com.doceraiz.repository.ClienteRepository;
import com.doceraiz.service.EncomendaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/encomendas")
public class EncomendaController {

    private final EncomendaService encomendaService;
    private final ClienteRepository clienteRepository;

    public EncomendaController(EncomendaService encomendaService,
                               ClienteRepository clienteRepository) {
        this.encomendaService = encomendaService;
        this.clienteRepository = clienteRepository;
    }

    @PostMapping
    public ResponseEntity<EncomendaResponseDTO> criarEncomenda(
            @Valid @RequestBody EncomendaRequestDTO dados,
            @AuthenticationPrincipal UsuarioEntity usuario) {
        validarClienteDaOperacao(usuario, dados.clienteId());
        EncomendaResponseDTO resposta = encomendaService.cadastrar(dados, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping
    public ResponseEntity<List<EncomendaResponseDTO>> listarEncomendas(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) StatusEncomenda status,
            @AuthenticationPrincipal UsuarioEntity usuario) {
        if (usuario.getPerfil() == PerfilUsuario.ADMIN) {
            if (clienteId != null && status != null) {
                return ResponseEntity.ok(encomendaService.listarPorClienteEStatus(clienteId, status));
            }
            if (clienteId != null) return ResponseEntity.ok(encomendaService.listarPorCliente(clienteId));
            if (status != null) return ResponseEntity.ok(encomendaService.listarPorStatus(status));
            return ResponseEntity.ok(encomendaService.listarTodas());
        }

        Long proprioClienteId = obterClienteDoUsuario(usuario.getId()).getId();
        if (clienteId != null && !clienteId.equals(proprioClienteId)) {
            throw new AccessDeniedException("Acesso não autorizado.");
        }
        return ResponseEntity.ok(status == null
                ? encomendaService.listarPorCliente(proprioClienteId)
                : encomendaService.listarPorClienteEStatus(proprioClienteId, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EncomendaResponseDTO> buscarEncomenda(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioEntity usuario) {
        EncomendaResponseDTO encomenda = encomendaService.buscarPorId(id);
        validarAcessoEncomenda(usuario, encomenda);
        return ResponseEntity.ok(encomenda);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EncomendaResponseDTO> atualizarStatus(
            @PathVariable Long id,
            @RequestParam StatusEncomenda novoStatus,
            @AuthenticationPrincipal UsuarioEntity usuario) {
        exigirAdministrador(usuario);
        return ResponseEntity.ok(encomendaService.atualizarStatus(id, novoStatus, usuario));
    }

    @GetMapping("/{id}/historico")
    public ResponseEntity<List<HistoricoEncomendaResponseDTO>> consultarHistorico(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioEntity usuario) {
        validarAcessoEncomenda(usuario, encomendaService.buscarPorId(id));
        return ResponseEntity.ok(encomendaService.consultarHistorico(id));
    }

    private void validarClienteDaOperacao(UsuarioEntity usuario, Long clienteId) {
        if (usuario.getPerfil() == PerfilUsuario.ADMIN) return;
        ClienteEntity proprioCliente = obterClienteDoUsuario(usuario.getId());
        if (!proprioCliente.getId().equals(clienteId)) {
            throw new AccessDeniedException("Acesso não autorizado.");
        }
    }

    private void validarAcessoEncomenda(UsuarioEntity usuario, EncomendaResponseDTO encomenda) {
        if (usuario.getPerfil() == PerfilUsuario.ADMIN) return;
        Long proprioClienteId = obterClienteDoUsuario(usuario.getId()).getId();
        if (!proprioClienteId.equals(encomenda.clienteId())) {
            throw new AccessDeniedException("Acesso não autorizado.");
        }
    }

    private void exigirAdministrador(UsuarioEntity usuario) {
        if (usuario.getPerfil() != PerfilUsuario.ADMIN) {
            throw new AccessDeniedException("Acesso não autorizado.");
        }
    }

    private ClienteEntity obterClienteDoUsuario(Long usuarioId) {
        return clienteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
    }
}
