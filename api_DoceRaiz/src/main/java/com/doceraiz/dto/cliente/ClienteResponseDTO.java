package com.doceraiz.dto.cliente;

public record ClienteResponseDTO(

        Long id,
        String nome,
        String telefone,
        Long usuarioId,
        String email

) {}