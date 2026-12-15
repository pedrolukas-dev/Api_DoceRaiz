package com.doceraiz.dto.encomenda;

import com.doceraiz.enums.StatusEncomenda;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record EncomendaResponseDTO(

        Long id,
        Long clienteId,
        String clienteNome,
        LocalDateTime dataSolicitacao,
        LocalDate dataPretendida,
        StatusEncomenda status,
        String observacoes,
        BigDecimal valorTotal,
        List<ItemEncomendaResponseDTO> itens

) {

    public record ItemEncomendaResponseDTO(
            Long produtoId,
            String produtoNome,
            Integer quantidade,
            BigDecimal precoUnitario,
            BigDecimal subtotal
    ) {}

}