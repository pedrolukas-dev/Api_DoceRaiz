package com.doceraiz.dto.cliente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequestDTO(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 120)
        String nome,

        String telefone,

        @NotNull(message = "O usuário é obrigatório")
        Long usuarioId

) {}