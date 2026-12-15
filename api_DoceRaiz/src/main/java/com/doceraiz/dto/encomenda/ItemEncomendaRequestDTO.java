package com.doceraiz.dto.encomenda;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemEncomendaRequestDTO(

        @NotNull(message = "O produto é obrigatório")
        Long produtoId,

        @NotNull(message = "A quantidade é obrigatória")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade

) {}