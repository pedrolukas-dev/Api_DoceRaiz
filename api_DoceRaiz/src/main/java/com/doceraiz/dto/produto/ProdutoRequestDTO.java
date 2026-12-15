package com.doceraiz.dto.produto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProdutoRequestDTO(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 120)
        String nome,

        @Size(max = 500)
        String descricao,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
        BigDecimal preco,

        @Size(max = 500)
        String imagem,

        Boolean disponivel,

        @NotNull(message = "A categoria é obrigatória")
        Long categoriaId

) {}