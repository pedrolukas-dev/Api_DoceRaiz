package com.doceraiz.dto.encomenda;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record EncomendaRequestDTO(

        @NotNull(message = "O cliente é obrigatório")
        Long clienteId,

        @NotNull(message = "A data pretendida é obrigatória")
        LocalDate dataPretendida,

        @Size(max = 500)
        String observacoes,

        @NotEmpty(message = "A encomenda deve possuir pelo menos um item")
        List<@Valid ItemEncomendaRequestDTO> itens

) {}