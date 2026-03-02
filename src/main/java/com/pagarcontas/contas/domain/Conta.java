package com.pagarcontas.contas.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * -- Para não esquecer kkk ---
 * @Entity - Marca como entidade JPA (tabela no banco)
 * @Table - Define nome da tabela
 * @Data - Lombok: gera getters, setters, toString, etc.
 */
@Entity
@Table(name = "contas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conta {

    /**
     * ID: Identificador único
     * @Id - Chave primária
     * @GeneratedValue - Geração automática (auto-incremento)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * DESCRIÇÃO: Nome da conta
     * Ex: "Internet", "Aluguel", "Energia"
     */
    @Column(nullable = false)
    private String descricao;

    /**
     * VALOR: Valor monetário
     * BigDecimal - TIPO CORRETO PARA DINHEIRO
     * precision=10, scale=2 - Ex: 99999999.99
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    /**
     * DATA_VENCIMENTO: Data limite para pagamento
     * LocalDate - API moderna de datas (Java 8+)
     */
    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;

    /**
     * DATA_PAGAMENTO: Data efetiva do pagamento
     * Opcional - só preenchido quando paga
     */
    @Column(name = "data_pagamento")
    private LocalDate dataPagamento;

    /**
     * SITUACAO: Status da conta
     * @Enumerated - Salva o nome do enum (ex: "PENDENTE")
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Situacao situacao;

    /**
     * ENUM: Estados possíveis da conta
     */
    public enum Situacao {
        PENDENTE,
        PAGO,
        ATRASADO
    }

    /**
     * Regra de negócio dentro da entidade (DDD Rico).
     * A entidade "sabe" como se pagar.
     *
     * @throws IllegalStateException se já estiver paga
     */
    public void pagar() {
        if (this.situacao == Situacao.PAGO) {
            throw new IllegalStateException("Conta já está paga.");
        }
        this.situacao = Situacao.PAGO;
        this.dataPagamento = LocalDate.now();
    }

    /**
     * MÉTODO DE DOMÍNIO: VERIFICAR ATRASO
     *
     * @return true se vencida e não paga
     */
    public boolean estaAtrasada() {
        return this.situacao == Situacao.PENDENTE
                && LocalDate.now().isAfter(this.dataVencimento);
    }
}