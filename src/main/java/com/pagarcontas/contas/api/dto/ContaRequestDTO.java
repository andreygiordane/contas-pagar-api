package com.pagarcontas.contas.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ContaRequestDTO {

    private String descricao;
    private BigDecimal valor;
    private LocalDate dataVencimento;

    public ContaRequestDTO() {}

    public ContaRequestDTO(String descricao, BigDecimal valor, LocalDate dataVencimento) {
        this.descricao = descricao;
        this.valor = valor;
        this.dataVencimento = dataVencimento;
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
}
