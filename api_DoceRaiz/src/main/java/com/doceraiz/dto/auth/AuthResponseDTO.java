
package com.doceraiz.dto.auth;

public record AuthResponseDTO(
        Long usuarioId,
        String nome,
        String email,
        String perfil
) {}
