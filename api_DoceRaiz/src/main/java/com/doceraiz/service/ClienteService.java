package com.doceraiz.service;

import com.doceraiz.entity.ClienteEntity;
import com.doceraiz.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<ClienteEntity> listarTodos() {
        return clienteRepository.findAll();
    }

    public ClienteEntity buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado."));
    }

    public ClienteEntity buscarPorUsuario(Long usuarioId) {
        return clienteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado."));
    }

    @Transactional
    public ClienteEntity cadastrar(ClienteEntity cliente) {

        if (cliente.getUsuario() == null) {
            throw new RuntimeException("É necessário informar o usuário do cliente.");
        }

        if (clienteRepository.existsByUsuarioId(cliente.getUsuario().getId())) {
            throw new RuntimeException("Este usuário já possui um cadastro de cliente.");
        }

        return clienteRepository.save(cliente);
    }

    @Transactional
    public ClienteEntity atualizar(Long id, ClienteEntity clienteAtualizado) {

        ClienteEntity cliente = buscarPorId(id);

        cliente.setNome(clienteAtualizado.getNome());
        cliente.setTelefone(clienteAtualizado.getTelefone());

        return clienteRepository.save(cliente);
    }

    @Transactional
    public void excluir(Long id) {
        ClienteEntity cliente = buscarPorId(id);
        clienteRepository.delete(cliente);
    }
}