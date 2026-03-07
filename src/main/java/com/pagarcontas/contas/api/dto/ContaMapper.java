package com.pagarcontas.contas.api.dto;

import com.pagarcontas.contas.domain.Conta;

public class ContaMapper {

    public static Conta toEntity(ContaRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Conta conta = new Conta();
        conta.setDescricao(dto.getDescricao());
        conta.setValor(dto.getValor());
        conta.setDataVencimento(dto.getDataVencimento());
        return conta;
    }

    public static ContaResponseDTO toDTO(Conta conta) {
        if (conta == null) {
            return null;
        }
        ContaResponseDTO dto = new ContaResponseDTO();
        dto.setId(conta.getId());
        dto.setDescricao(conta.getDescricao());
        dto.setValor(conta.getValor());
        dto.setDataVencimento(conta.getDataVencimento());
        dto.setDataPagamento(conta.getDataPagamento());
        dto.setSituacao(conta.getSituacao());
        return dto;
    }
}
