
package com.doceraiz.service;

import com.doceraiz.dto.auth.AuthResponseDTO;
import com.doceraiz.dto.auth.CadastroRequestDTO;
import com.doceraiz.dto.auth.LoginRequestDTO;
import com.doceraiz.entity.ClienteEntity;
import com.doceraiz.entity.UsuarioEntity;
import com.doceraiz.enums.PerfilUsuario;
import com.doceraiz.exception.EmailJaCadastradoException;
import com.doceraiz.exception.AutenticacaoInvalidaException;
import com.doceraiz.repository.ClienteRepository;
import com.doceraiz.repository.UsuarioRepository;
import com.doceraiz.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponseDTO cadastrar(CadastroRequestDTO dados) {

        String email = dados.email().trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByEmail(email)) {
            throw new EmailJaCadastradoException(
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
                usuarioSalvo.getPerfil().name(),
                null
        );
    }

    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO dados) {
        String email = dados.email().trim().toLowerCase(Locale.ROOT);
        UsuarioEntity usuario = usuarioRepository.findByEmail(email)
                .filter(u -> Boolean.TRUE.equals(u.getAtivo()))
                .filter(u -> passwordEncoder.matches(dados.senha(), u.getSenha()))
                .orElseThrow(AutenticacaoInvalidaException::new);

        return new AuthResponseDTO(
                usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getPerfil().name(), jwtService.gerarToken(usuario)
        );
    }
}
