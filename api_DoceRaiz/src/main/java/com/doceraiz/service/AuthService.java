
package com.doceraiz.service;

import com.doceraiz.dto.auth.AuthResponseDTO;
import com.doceraiz.dto.auth.CadastroRequestDTO;
import com.doceraiz.entity.ClienteEntity;
import com.doceraiz.entity.UsuarioEntity;
import com.doceraiz.enums.PerfilUsuario;
import com.doceraiz.exception.RegraNegocioException;
import com.doceraiz.repository.ClienteRepository;
import com.doceraiz.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponseDTO cadastrar(CadastroRequestDTO dados) {

        String email = dados.email().trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByEmail(email)) {
            throw new RegraNegocioException(
                    "Este e-mail já está cadastrado."
            );
        }

        UsuarioEntity usuario = UsuarioEntity.builder()
                .nome(dados.nome().trim())
                .email(email)
                .senha(passwordEncoder.encode(dados.senha()))
                .perfil(PerfilUsuario.CLIENTE)
                .ativo(true)
                .build();

        UsuarioEntity usuarioSalvo = usuarioRepository.save(usuario);

        ClienteEntity cliente = ClienteEntity.builder()
                .usuario(usuarioSalvo)
                .nome(dados.nome().trim())
                .telefone(dados.telefone())
                .build();

        clienteRepository.save(cliente);

        return new AuthResponseDTO(
                usuarioSalvo.getId(),
                usuarioSalvo.getNome(),
                usuarioSalvo.getEmail(),
                usuarioSalvo.getPerfil().name()
        );
    }
}
