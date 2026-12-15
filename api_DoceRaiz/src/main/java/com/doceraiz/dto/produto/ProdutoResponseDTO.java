package com.doceraiz.dto.produto;

import java.math.BigDecimal;

public record ProdutoResponseDTO(

        Long id,
        String nome,
        String descricao,
        BigDecimal preco,
        String imagem,
        Boolean disponivel,
        Long categoriaId,
        String categoriaNome

) {}