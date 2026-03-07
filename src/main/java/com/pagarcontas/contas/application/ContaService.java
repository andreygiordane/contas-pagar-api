package com.pagarcontas.contas.application;

import com.pagarcontas.contas.domain.Conta;
import com.pagarcontas.contas.infrastructure.ContaRepository;
import com.pagarcontas.contas.api.dto.ContaRequestDTO;
import com.pagarcontas.contas.api.dto.ContaResponseDTO;
import com.pagarcontas.contas.api.dto.ContaMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


@Service
@Transactional
public class ContaService {

    private final ContaRepository repository;

    public ContaService(ContaRepository repository) {
        this.repository = repository;
    }


    public ContaResponseDTO criar(ContaRequestDTO dto) {
        if (dto.getValor() == null || dto.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
        if (dto.getDescricao() == null || dto.getDescricao().isBlank()) {
            throw new IllegalArgumentException("A descrição é obrigatória.");
        }
        if (dto.getDataVencimento() == null) {
            throw new IllegalArgumentException("A data de vencimento é obrigatória.");
        }
        Conta conta = ContaMapper.toEntity(dto);
        conta.setSituacao(Conta.Situacao.PENDENTE);
        Conta saved = repository.save(conta);
        return ContaMapper.toDTO(saved);
    }


    public ContaResponseDTO atualizar(Long id, ContaRequestDTO dto) {
        Conta conta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada: " + id));
        conta.setDescricao(dto.getDescricao());
        conta.setValor(dto.getValor());
        conta.setDataVencimento(dto.getDataVencimento());
        Conta saved = repository.save(conta);
        return ContaMapper.toDTO(saved);
    }


    public ContaResponseDTO pagarConta(Long id) {
        Conta conta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada: " + id));
        conta.pagar();
        Conta saved = repository.save(conta);
        return ContaMapper.toDTO(saved);
    }


    public Page<ContaResponseDTO> listar(LocalDate inicio, LocalDate fim, String descricao, Pageable pageable) {
        if (inicio == null) inicio = LocalDate.now().minusYears(10);
        if (fim == null) fim = LocalDate.now().plusYears(10);
        if (descricao == null) descricao = "";
        Page<Conta> contas = repository.findByDataVencimentoBetweenAndDescricaoContainingIgnoreCase(inicio, fim, descricao, pageable);
        return contas.map(ContaMapper::toDTO);
    }


    public ContaResponseDTO buscarPorId(Long id) {
        Conta conta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada: " + id));
        return ContaMapper.toDTO(conta);
    }


    public BigDecimal totalPagoPorPeriodo(LocalDate inicio, LocalDate fim) {
        return repository.somarValorPagoPorPeriodo(inicio, fim);
    }


    public void deletar(Long id) {

        buscarPorId(id);
        repository.deleteById(id);
    }


    public void importarCsv(MultipartFile file) throws Exception {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo CSV está vazio.");
        }
        BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()));
        String linha;
        int linhaNumero = 0;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        List<Conta> contasParaSalvar = new ArrayList<>();

        while ((linha = br.readLine()) != null) {
            linhaNumero++;
            if (linhaNumero == 1) continue;
            String[] colunas = linha.split(",");
            if (colunas.length < 3) {
                throw new IllegalArgumentException("Linha " + linhaNumero + ": Formato inválido");
            }
            
            String descricao = colunas[0].trim();
            BigDecimal valor = new BigDecimal(colunas[1].trim());
            LocalDate dataVencimento = LocalDate.parse(colunas[2].trim(), formatter);
            
            if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Linha " + linhaNumero + ": O valor deve ser maior que zero.");
            }
            if (descricao.isBlank()) {
                throw new IllegalArgumentException("Linha " + linhaNumero + ": A descrição é obrigatória.");
            }
            
            Conta conta = new Conta();
            conta.setDescricao(descricao);
            conta.setValor(valor);
            conta.setDataVencimento(dataVencimento);
            conta.setSituacao(Conta.Situacao.PENDENTE);
            
            contasParaSalvar.add(conta);
        }
        br.close();
        
        if (!contasParaSalvar.isEmpty()) {
            repository.saveAll(contasParaSalvar);
        }
    }
}
