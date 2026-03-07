package com.pagarcontas.contas.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;


@Entity
@Table(name = "contas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conta {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false)
    private String descricao;


    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;


    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;


    @Column(name = "data_pagamento")
    private LocalDate dataPagamento;


    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Situacao situacao;


    public enum Situacao {
        PENDENTE,
        PAGO,
        ATRASADO
    }


    public void pagar() {
        if (this.situacao == Situacao.PAGO) {
            throw new IllegalStateException("Conta já está paga.");
        }
        this.situacao = Situacao.PAGO;
        this.dataPagamento = LocalDate.now();
    }


    public boolean estaAtrasada() {
        return this.situacao == Situacao.PENDENTE
                && LocalDate.now().isAfter(this.dataVencimento);
    }
}