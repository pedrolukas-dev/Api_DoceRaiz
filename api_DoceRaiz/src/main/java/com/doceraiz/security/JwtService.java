package com.doceraiz.security;

import com.doceraiz.entity.UsuarioEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final String segredo;
    private final long expiracaoMs;

    public JwtService(
            @Value("${app.jwt.secret}") String segredo,
            @Value("${app.jwt.expiration-ms}") long expiracaoMs) {
        this.segredo = segredo;
        this.expiracaoMs = expiracaoMs;
    }

    public String gerarToken(UsuarioEntity usuario) {
        Date agora = new Date();
        return Jwts.builder()
                .subject(usuario.getId().toString())
                .claim("perfil", usuario.getPerfil().name())
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + expiracaoMs))
                .signWith(chave())
                .compact();
    }

    public Claims validarEObterClaims(String token) {
        return Jwts.parser()
                .verifyWith(chave())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey chave() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(segredo));
    }
}
