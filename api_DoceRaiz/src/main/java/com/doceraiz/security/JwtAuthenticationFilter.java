package com.doceraiz.security;

import com.doceraiz.entity.UsuarioEntity;
import com.doceraiz.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            autenticar(header.substring(7));
        }
        filterChain.doFilter(request, response);
    }

    private void autenticar(String token) {
        try {
            Claims claims = jwtService.validarEObterClaims(token);
            Long usuarioId = Long.valueOf(claims.getSubject());
            usuarioRepository.findById(usuarioId)
                    .filter(usuario -> Boolean.TRUE.equals(usuario.getAtivo()))
                    .filter(usuario -> usuario.getPerfil().name().equals(claims.get("perfil", String.class)))
                    .ifPresent(this::definirAutenticacao);
        } catch (JwtException | IllegalArgumentException ignored) {
            SecurityContextHolder.clearContext();
        }
    }

    private void definirAutenticacao(UsuarioEntity usuario) {
        var authentication = new UsernamePasswordAuthenticationToken(
                usuario, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name()))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
