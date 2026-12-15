package com.doceraiz.dto.dashboard;

public record DashboardResponseDTO(

        Long totalProdutos,
        Long totalCategorias,
        Long totalClientes,
        Long totalEncomendas,
        Long encomendasPendentes,
        Long encomendasEmProducao,
        Long encomendasConcluidas

) {}