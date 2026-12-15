
package com.doceraiz.dto.encomenda;

import com.doceraiz.enums.StatusEncomenda;

import java.time.LocalDateTime;

public record HistoricoEncomendaResponseDTO(
        Long id,
        Long encomendaId,
        StatusEncomenda statusAnterior,
        StatusEncomenda statusNovo,
        LocalDateTime dataAlteracao,
        Long usuarioId,
        String usuarioNome
) {
}
