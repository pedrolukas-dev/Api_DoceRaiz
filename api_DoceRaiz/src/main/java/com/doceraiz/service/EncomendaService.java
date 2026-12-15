
package com.doceraiz.service;

import com.doceraiz.dto.encomenda.EncomendaRequestDTO;
import com.doceraiz.dto.encomenda.EncomendaResponseDTO;
import com.doceraiz.dto.encomenda.HistoricoEncomendaResponseDTO;
import com.doceraiz.dto.encomenda.ItemEncomendaRequestDTO;
import com.doceraiz.entity.ClienteEntity;
import com.doceraiz.entity.EncomendaEntity;
import com.doceraiz.entity.HistoricoEncomendaEntity;
import com.doceraiz.entity.ItemEncomendaEntity;
import com.doceraiz.entity.ProdutoEntity;
import com.doceraiz.entity.UsuarioEntity;
import com.doceraiz.enums.StatusEncomenda;
import com.doceraiz.exception.RecursoNaoEncontradoException;
import com.doceraiz.exception.RegraNegocioException;
import com.doceraiz.repository.ClienteRepository;
import com.doceraiz.repository.EncomendaRepository;
import com.doceraiz.repository.HistoricoEncomendaRepository;
import com.doceraiz.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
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

    @Transactional(readOnly = true)
    public List<EncomendaResponseDTO> listarTodas() {
        return encomendaRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public EncomendaResponseDTO buscarPorId(Long id) {
        return converterParaDTO(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public List<EncomendaResponseDTO> listarPorCliente(Long clienteId) {
        return encomendaRepository.findByClienteId(clienteId)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EncomendaResponseDTO> listarPorStatus(StatusEncomenda status) {
        return encomendaRepository.findByStatus(status)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EncomendaResponseDTO> listarPorClienteEStatus(Long clienteId, StatusEncomenda status) {
        return encomendaRepository.findByClienteIdAndStatus(clienteId, status)
                .stream().map(this::converterParaDTO).toList();
    }

    @Transactional
    public EncomendaResponseDTO cadastrar(
            EncomendaRequestDTO dados,
            UsuarioEntity usuarioResponsavel
    ) {

        validarUsuarioResponsavel(usuarioResponsavel);

        if (dados.dataPretendida().isBefore(LocalDate.now())) {
            throw new RegraNegocioException(
                    "A data pretendida não pode ser anterior à data atual."
            );
        }

        ClienteEntity cliente = clienteRepository.findById(dados.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Cliente não encontrado."
                ));

        EncomendaEntity encomenda = EncomendaEntity.builder()
                .cliente(cliente)
                .dataPretendida(dados.dataPretendida())
                .observacoes(dados.observacoes())
                .status(StatusEncomenda.PENDENTE)
                .valorTotal(BigDecimal.ZERO)
                .build();

        List<ItemEncomendaEntity> itens = new ArrayList<>();
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemEncomendaRequestDTO itemDTO : dados.itens()) {

            if (itemDTO == null ||
                    itemDTO.produtoId() == null ||
                    itemDTO.quantidade() == null ||
                    itemDTO.quantidade() <= 0) {

                throw new RegraNegocioException(
                        "Os itens devem possuir produto e quantidade válida."
                );
            }

            ProdutoEntity produto = produtoRepository.findById(itemDTO.produtoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Produto não encontrado: " + itemDTO.produtoId()
                    ));

            if (!Boolean.TRUE.equals(produto.getDisponivel())) {
                throw new RegraNegocioException(
                        "O produto " + produto.getNome() + " não está disponível."
                );
            }

            BigDecimal precoUnitario = produto.getPreco();

            BigDecimal subtotal = precoUnitario.multiply(
                    BigDecimal.valueOf(itemDTO.quantidade())
            );

            ItemEncomendaEntity item = ItemEncomendaEntity.builder()
                    .encomenda(encomenda)
                    .produto(produto)
                    .quantidade(itemDTO.quantidade())
                    .precoUnitario(precoUnitario)
                    .build();

            itens.add(item);
            valorTotal = valorTotal.add(subtotal);
        }

        encomenda.setItens(itens);
        encomenda.setValorTotal(valorTotal);

        EncomendaEntity encomendaSalva = encomendaRepository.save(encomenda);

        registrarHistorico(
                encomendaSalva,
                null,
                StatusEncomenda.PENDENTE,
                usuarioResponsavel
        );

        return converterParaDTO(encomendaSalva);
    }

    @Transactional
    public EncomendaResponseDTO atualizarStatus(
            Long id,
            StatusEncomenda novoStatus,
            UsuarioEntity usuarioResponsavel
    ) {

        validarUsuarioResponsavel(usuarioResponsavel);

        if (novoStatus == null) {
            throw new RegraNegocioException(
                    "O novo status da encomenda é obrigatório."
            );
        }

        EncomendaEntity encomenda = buscarEntidadePorId(id);

        StatusEncomenda statusAnterior = encomenda.getStatus();

        if (statusAnterior == novoStatus) {
            throw new RegraNegocioException(
                    "A encomenda já possui esse status."
            );
        }

        if (statusAnterior == StatusEncomenda.CANCELADO ||
                statusAnterior == StatusEncomenda.CONCLUIDO) {

            throw new RegraNegocioException(
                    "Não é possível alterar uma encomenda finalizada ou cancelada."
            );
        }

        encomenda.setStatus(novoStatus);

        EncomendaEntity encomendaSalva = encomendaRepository.save(encomenda);

        registrarHistorico(
                encomendaSalva,
                statusAnterior,
                novoStatus,
                usuarioResponsavel
        );

        return converterParaDTO(encomendaSalva);
    }

    @Transactional(readOnly = true)
    public List<HistoricoEncomendaResponseDTO> consultarHistorico(
            Long encomendaId
    ) {

        buscarEntidadePorId(encomendaId);

        return historicoRepository
                .findByEncomendaIdOrderByDataAlteracaoDesc(encomendaId)
                .stream()
                .map(historico -> new HistoricoEncomendaResponseDTO(
                        historico.getId(),
                        historico.getEncomenda().getId(),
                        historico.getStatusAnterior(),
                        historico.getStatusNovo(),
                        historico.getDataAlteracao(),
                        historico.getUsuario().getId(),
                        historico.getUsuario().getNome()
                ))
                .toList();
    }

    private EncomendaEntity buscarEntidadePorId(Long id) {
        return encomendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Encomenda não encontrada."
                ));
    }

    private void validarUsuarioResponsavel(UsuarioEntity usuarioResponsavel) {
        if (usuarioResponsavel == null || usuarioResponsavel.getId() == null) {
            throw new RegraNegocioException(
                    "O usuário responsável pela operação é obrigatório."
            );
        }
    }

    private void registrarHistorico(
            EncomendaEntity encomenda,
            StatusEncomenda statusAnterior,
            StatusEncomenda statusNovo,
            UsuarioEntity usuarioResponsavel
    ) {

        HistoricoEncomendaEntity historico = HistoricoEncomendaEntity.builder()
                .encomenda(encomenda)
                .statusAnterior(statusAnterior)
                .statusNovo(statusNovo)
                .dataAlteracao(LocalDateTime.now())
                .usuario(usuarioResponsavel)
                .build();

        historicoRepository.save(historico);
    }

    private EncomendaResponseDTO converterParaDTO(EncomendaEntity encomenda) {

        List<EncomendaResponseDTO.ItemEncomendaResponseDTO> itensDTO =
                encomenda.getItens()
                        .stream()
                        .map(item -> {
                            BigDecimal subtotal = item.getPrecoUnitario()
                                    .multiply(BigDecimal.valueOf(item.getQuantidade()));

                            return new EncomendaResponseDTO.ItemEncomendaResponseDTO(
                                    item.getProduto().getId(),
                                    item.getProduto().getNome(),
                                    item.getQuantidade(),
                                    item.getPrecoUnitario(),
                                    subtotal
                            );
                        })
                        .toList();

        return new EncomendaResponseDTO(
                encomenda.getId(),
                encomenda.getCliente().getId(),
                encomenda.getCliente().getNome(),
                encomenda.getDataSolicitacao(),
                encomenda.getDataPretendida(),
                encomenda.getStatus(),
                encomenda.getObservacoes(),
                encomenda.getValorTotal(),
                itensDTO
        );
    }
}
