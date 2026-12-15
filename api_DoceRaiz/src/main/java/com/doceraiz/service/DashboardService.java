
package com.doceraiz.service;

import com.doceraiz.dto.dashboard.DashboardResponseDTO;
import com.doceraiz.enums.StatusEncomenda;
import com.doceraiz.repository.CategoriaRepository;
import com.doceraiz.repository.ClienteRepository;
import com.doceraiz.repository.EncomendaRepository;
import com.doceraiz.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ClienteRepository clienteRepository;
    private final EncomendaRepository encomendaRepository;

    public DashboardService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository,
            ClienteRepository clienteRepository,
            EncomendaRepository encomendaRepository
    ) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.clienteRepository = clienteRepository;
        this.encomendaRepository = encomendaRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponseDTO obterResumo() {

        return new DashboardResponseDTO(
                produtoRepository.count(),
                categoriaRepository.count(),
                clienteRepository.count(),
                encomendaRepository.count(),
                encomendaRepository.countByStatus(StatusEncomenda.PENDENTE),
                encomendaRepository.countByStatus(StatusEncomenda.EM_PRODUCAO),
                encomendaRepository.countByStatus(StatusEncomenda.CONCLUIDO)
        );
    }
}
