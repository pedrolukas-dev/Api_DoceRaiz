
package com.doceraiz.service;

import com.doceraiz.dto.cliente.ClienteRequestDTO;
import com.doceraiz.dto.cliente.ClienteResponseDTO;
import com.doceraiz.entity.ClienteEntity;
import com.doceraiz.entity.UsuarioEntity;
import com.doceraiz.exception.RecursoNaoEncontradoException;
import com.doceraiz.exception.RegraNegocioException;
import com.doceraiz.repository.ClienteRepository;
import com.doceraiz.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public ClienteService(
            ClienteRepository clienteRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {
        return converterParaDTO(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorUsuario(Long usuarioId) {

        ClienteEntity cliente = clienteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Cliente não encontrado."
                ));

        return converterParaDTO(cliente);
    }

    @Transactional
    public ClienteResponseDTO cadastrar(ClienteRequestDTO dados) {

        UsuarioEntity usuario = usuarioRepository.findById(dados.usuarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuário não encontrado."
                ));

        if (clienteRepository.existsByUsuarioId(dados.usuarioId())) {
            throw new RegraNegocioException(
                    "Este usuário já possui um cadastro de cliente."
            );
        }

        ClienteEntity cliente = ClienteEntity.builder()
                .usuario(usuario)
                .nome(dados.nome().trim())
                .telefone(dados.telefone())
                .build();

        ClienteEntity clienteSalvo = clienteRepository.save(cliente);

        return converterParaDTO(clienteSalvo);
    }

    @Transactional
    public ClienteResponseDTO atualizar(
            Long id,
            ClienteRequestDTO dados
    ) {

        ClienteEntity cliente = buscarEntidadePorId(id);

        cliente.setNome(dados.nome().trim());
        cliente.setTelefone(dados.telefone());

        ClienteEntity clienteAtualizado =
                clienteRepository.save(cliente);

        return converterParaDTO(clienteAtualizado);
    }

    @Transactional
    public void excluir(Long id) {
        ClienteEntity cliente = buscarEntidadePorId(id);
        clienteRepository.delete(cliente);
    }

    private ClienteEntity buscarEntidadePorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Cliente não encontrado."
                ));
    }

    private ClienteResponseDTO converterParaDTO(
            ClienteEntity cliente
    ) {
        return new ClienteResponseDTO(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.getUsuario().getId(),
                cliente.getUsuario().getEmail()
        );
    }
}
