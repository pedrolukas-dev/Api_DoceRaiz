package com.doceraiz.service;

import com.doceraiz.entity.ClienteEntity;
import com.doceraiz.entity.EncomendaEntity;
import com.doceraiz.entity.HistoricoEncomendaEntity;
import com.doceraiz.entity.ItemEncomendaEntity;
import com.doceraiz.entity.ProdutoEntity;
import com.doceraiz.entity.UsuarioEntity;
import com.doceraiz.enums.StatusEncomenda;
import com.doceraiz.repository.ClienteRepository;
import com.doceraiz.repository.EncomendaRepository;
import com.doceraiz.repository.HistoricoEncomendaRepository;
import com.doceraiz.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EncomendaService {

    private final EncomendaRepository encomendaRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final HistoricoEncomendaRepository historicoRepository;

    public EncomendaService(
            EncomendaRepository encomendaRepository,
            ClienteRepository clienteRepository,
            ProdutoRepository produtoRepository,
            HistoricoEncomendaRepository historicoRepository
    ) {
        this.encomendaRepository = encomendaRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
        this.historicoRepository = historicoRepository;
    }

    public List<EncomendaEntity> listarTodas() {
        return encomendaRepository.findAll();
    }

    public EncomendaEntity buscarPorId(Long id) {
        return encomendaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Encomenda não encontrada."));
    }

    public List<EncomendaEntity> listarPorCliente(Long clienteId) {
        return encomendaRepository.findByClienteId(clienteId);
    }

    public List<EncomendaEntity> listarPorStatus(StatusEncomenda status) {
        return encomendaRepository.findByStatus(status);
    }

    @Transactional
    public EncomendaEntity cadastrar(
            Long clienteId,
            List<ItemEncomendaEntity> itens
    ) {

        if (itens == null || itens.isEmpty()) {
            throw new RuntimeException("A encomenda precisa possuir pelo menos um item.");
        }

        ClienteEntity cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado."));

        EncomendaEntity encomenda = new EncomendaEntity();
        encomenda.setCliente(cliente);
        encomenda.setStatus(StatusEncomenda.PENDENTE);

        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemEncomendaEntity item : itens) {

            if (item.getQuantidade() <= 0) {
                throw new RuntimeException("A quantidade deve ser maior que zero.");
            }

            if (item.getProduto() == null) {
                throw new RuntimeException("Produto não informado.");
            }

            ProdutoEntity produto = produtoRepository.findById(item.getProduto().getId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado."));

            if (!Boolean.TRUE.equals(produto.getDisponivel())) {
                throw new RuntimeException("O produto " + produto.getNome() + " não está disponível.");
            }

            item.setProduto(produto);
            item.setPrecoUnitario(produto.getPreco());
            item.setEncomenda(encomenda);

            BigDecimal subtotal = produto.getPreco()
                    .multiply(BigDecimal.valueOf(item.getQuantidade()));

            valorTotal = valorTotal.add(subtotal);
        }

        encomenda.setItens(itens);
        encomenda.setValorTotal(valorTotal);

        EncomendaEntity encomendaSalva = encomendaRepository.save(encomenda);

        registrarHistorico(
                encomendaSalva,
                null,
                StatusEncomenda.PENDENTE,
                null
        );

        return encomendaSalva;
    }

    @Transactional
    public EncomendaEntity atualizarStatus(
            Long id,
            StatusEncomenda novoStatus,
            UsuarioEntity usuarioResponsavel
    ) {

        EncomendaEntity encomenda = buscarPorId(id);

        StatusEncomenda statusAnterior = encomenda.getStatus();

        if (statusAnterior == novoStatus) {
            throw new RuntimeException("A encomenda já possui esse status.");
        }

        if (statusAnterior == StatusEncomenda.CANCELADO ||
                statusAnterior == StatusEncomenda.CONCLUIDO) {
            throw new RuntimeException("Não é possível alterar uma encomenda finalizada ou cancelada.");
        }

        encomenda.setStatus(novoStatus);

        EncomendaEntity encomendaSalva = encomendaRepository.save(encomenda);

        registrarHistorico(
                encomendaSalva,
                statusAnterior,
                novoStatus,
                usuarioResponsavel
        );

        return encomendaSalva;
    }

    public List<HistoricoEncomendaEntity> consultarHistorico(Long encomendaId) {

        buscarPorId(encomendaId);

        return historicoRepository
                .findByEncomendaIdOrderByDataAlteracaoDesc(encomendaId);
    }

    private void registrarHistorico(
            EncomendaEntity encomenda,
            StatusEncomenda statusAnterior,
            StatusEncomenda statusNovo,
            UsuarioEntity usuarioResponsavel
    ) {

        HistoricoEncomendaEntity historico = new HistoricoEncomendaEntity();

        historico.setEncomenda(encomenda);
        historico.setStatusAnterior(statusAnterior);
        historico.setStatusNovo(statusNovo);
        historico.setDataAlteracao(LocalDateTime.now());
        historico.setUsuario(usuarioResponsavel);

        historicoRepository.save(historico);
    }
}