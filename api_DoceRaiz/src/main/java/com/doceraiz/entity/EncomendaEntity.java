
package com.doceraiz.entity;

import com.doceraiz.enums.StatusEncomenda;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "encomenda")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EncomendaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataSolicitacao;

    @Column(nullable = false)
    private LocalDate dataPretendida;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusEncomenda status;

    @Column(length = 1000)
    private String observacoes;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @OneToMany(mappedBy = "encomenda", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ItemEncomendaEntity> itens = new ArrayList<>();

    @OneToMany(mappedBy = "encomenda", cascade = CascadeType.ALL)
    @Builder.Default
    private List<HistoricoEncomendaEntity> historico = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (dataSolicitacao == null) {
            dataSolicitacao = LocalDateTime.now();
        }

        if (status == null) {
            status = StatusEncomenda.PENDENTE;
        }

        if (valorTotal == null) {
            valorTotal = BigDecimal.ZERO;
        }
    }
}
