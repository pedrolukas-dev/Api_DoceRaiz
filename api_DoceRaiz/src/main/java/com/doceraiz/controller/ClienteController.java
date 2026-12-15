
package com.doceraiz.controller;

import com.doceraiz.dto.cliente.ClienteRequestDTO;
import com.doceraiz.dto.cliente.ClienteResponseDTO;
import com.doceraiz.service.ClienteService;
import com.doceraiz.entity.UsuarioEntity;
import com.doceraiz.enums.PerfilUsuario;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.AccessDeniedException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponseDTO>> listarClientes() {
        return ResponseEntity.ok(clienteService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> buscarCliente(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioEntity usuario
    ) {
        ClienteResponseDTO cliente = clienteService.buscarPorId(id);
        validarAcesso(usuario, cliente.usuarioId());
        return ResponseEntity.ok(cliente);
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<ClienteResponseDTO> buscarPorUsuario(
            @PathVariable Long usuarioId,
            @AuthenticationPrincipal UsuarioEntity usuario
    ) {
        validarAcesso(usuario, usuarioId);
        return ResponseEntity.ok(
                clienteService.buscarPorUsuario(usuarioId)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDTO> atualizarCliente(
            @PathVariable Long id,
            @Valid @RequestBody ClienteRequestDTO dados,
            @AuthenticationPrincipal UsuarioEntity usuario
    ) {
        ClienteResponseDTO atual = clienteService.buscarPorId(id);
        validarAcesso(usuario, atual.usuarioId());
        return ResponseEntity.ok(
                clienteService.atualizar(id, dados)
        );
    }

    private void validarAcesso(UsuarioEntity usuario, Long usuarioDonoId) {
        if (usuario.getPerfil() != PerfilUsuario.ADMIN
                && !usuario.getId().equals(usuarioDonoId)) {
            throw new AccessDeniedException("Acesso não autorizado.");
        }
    }
}

