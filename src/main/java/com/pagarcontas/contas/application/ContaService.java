package com.pagarcontas.contas.application;

import com.pagarcontas.contas.domain.Conta;
import com.pagarcontas.contas.infrastructure.ContaRepository;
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

/**
 * @Service - Marca como componente Spring de serviço
 * @Transactional - Operações são transacionais (ACID)
 */
@Service
@Transactional
public class ContaService {

    private final ContaRepository repository;

    public ContaService(ContaRepository repository) {
        this.repository = repository;
    }

    /**
     * CRIAR CONTA
     */
    public Conta criar(Conta conta) {
        if (conta.getValor() == null || conta.getValor().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
        if (conta.getDescricao() == null || conta.getDescricao().isBlank()) {
            throw new IllegalArgumentException("A descrição é obrigatória.");
        }
        if (conta.getDataVencimento() == null) {
            throw new IllegalArgumentException("A data de vencimento é obrigatória.");
        }
        conta.setSituacao(Conta.Situacao.PENDENTE);
        return repository.save(conta);
    }

    /**
     * 2: ATUALIZAR CONTA
     */
    public Conta atualizar(Long id, Conta contaAtualizada) {
        Conta conta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada: " + id));
        conta.setDescricao(contaAtualizada.getDescricao());
        conta.setValor(contaAtualizada.getValor());
        conta.setDataVencimento(contaAtualizada.getDataVencimento());
        return repository.save(conta);
    }

    /**
     * 3: PAGAR CONTA
     */
    public Conta pagarConta(Long id) {
        Conta conta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada: " + id));
        conta.pagar();
        return repository.save(conta);
    }

    /**
     * 4: LISTAR CONTAS
     */
    public Page<Conta> listar(LocalDate inicio, LocalDate fim, String descricao, Pageable pageable) {
        if (inicio == null) inicio = LocalDate.now().minusYears(10);
        if (fim == null) fim = LocalDate.now().plusYears(10);
        if (descricao == null) descricao = "";
        return repository.findByDataVencimentoBetweenAndDescricaoContainingIgnoreCase(inicio, fim, descricao, pageable);
    }

    /**
     * 5: BUSCAR POR ID
     */
    public Conta buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada: " + id));
    }

    /**
     * 6: TOTAL PAGO POR PERÍODO
     */
    public BigDecimal totalPagoPorPeriodo(LocalDate inicio, LocalDate fim) {
        return repository.somarValorPagoPorPeriodo(inicio, fim);
    }

    /**
     * 7: CONTA ATRASADA
     */
    @Transactional
    public Conta marcarComoAtrasado(Long id) {
        Conta conta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta não encontrada"));

        if (conta.getSituacao() == Conta.Situacao.PAGO) {
            throw new IllegalStateException("Conta já está paga, não pode ser atrasada.");
        }

        conta.setSituacao(Conta.Situacao.ATRASADO);
        return repository.save(conta);
    }

    /**
     * 8: EXCLUIR CONTA
     */
    public void deletar(Long id) {
        // Verifica se existe antes de deletar
        buscarPorId(id);
        repository.deleteById(id);
    }

    /**
     * 8: IMPORTAR CSV
     * Formato: descricao,valor,data_vencimento
     */
    public void importarCsv(MultipartFile file) throws Exception {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo CSV está vazio.");
        }
        BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()));
        String linha;
        int linhaNumero = 0;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        while ((linha = br.readLine()) != null) {
            linhaNumero++;
            if (linhaNumero == 1) continue; // Pula cabeçalho
            String[] colunas = linha.split(",");
            if (colunas.length < 3) {
                throw new IllegalArgumentException("Linha " + linhaNumero + ": Formato inválido");
            }
            Conta conta = new Conta();
            conta.setDescricao(colunas[0].trim());
            conta.setValor(new BigDecimal(colunas[1].trim()));
            conta.setDataVencimento(LocalDate.parse(colunas[2].trim(), formatter));
            criar(conta);
        }
        br.close();

    }
}
