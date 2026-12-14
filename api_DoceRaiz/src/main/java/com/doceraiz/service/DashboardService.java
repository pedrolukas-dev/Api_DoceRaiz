package com.doceraiz.service;

import com.doceraiz.enums.StatusEncomenda;
import com.doceraiz.repository.CategoriaRepository;
import com.doceraiz.repository.ClienteRepository;
import com.doceraiz.repository.EncomendaRepository;
import com.doceraiz.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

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

    public Map<String, Object> obterResumo() {

        Map<String, Object> resumo = new LinkedHashMap<>();

        resumo.put("totalProdutos", produtoRepository.count());
        resumo.put("totalCategorias", categoriaRepository.count());
        resumo.put("totalClientes", clienteRepository.count());
        resumo.put("totalEncomendas", encomendaRepository.count());

        resumo.put(
                "encomendasPendentes",
                encomendaRepository.findByStatus(StatusEncomenda.PENDENTE).size()
        );

        resumo.put(
                "encomendasEmProducao",
                encomendaRepository.findByStatus(StatusEncomenda.EM_PRODUCAO).size()
        );

        resumo.put(
                "encomendasConcluidas",
                encomendaRepository.findByStatus(StatusEncomenda.CONCLUIDO).size()
        );

        return resumo;
    }
}