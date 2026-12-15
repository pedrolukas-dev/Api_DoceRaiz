
package com.doceraiz.dto.auth;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthResponseDTO(
        Long usuarioId,
        String nome,
        String email,
        String perfil,
        String token
) {}
