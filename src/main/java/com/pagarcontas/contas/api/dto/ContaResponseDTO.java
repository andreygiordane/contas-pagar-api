package com.pagarcontas.contas.api.dto;

import com.pagarcontas.contas.domain.Conta;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ContaResponseDTO {

    private Long id;
    private String descricao;
    private BigDecimal valor;
    private LocalDate dataVencimento;
    private LocalDate dataPagamento;
    private Conta.Situacao situacao;

    public ContaResponseDTO() {}

    public ContaResponseDTO(Long id, String descricao, BigDecimal valor, LocalDate dataVencimento, LocalDate dataPagamento, Conta.Situacao situacao) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.dataVencimento = dataVencimento;
        this.dataPagamento = dataPagamento;
        this.situacao = situacao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public void setDataVencimento(LocalDate dataVencimento) {
        this.dataVencimento = dataVencimento;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public Conta.Situacao getSituacao() {
        return situacao;
    }

    public void setSituacao(Conta.Situacao situacao) {
        this.situacao = situacao;
    }
}
