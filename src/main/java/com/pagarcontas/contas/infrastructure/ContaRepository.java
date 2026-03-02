package com.pagarcontas.contas.infrastructure;

import com.pagarcontas.contas.domain.Conta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @Repository - Marca como componente Spring de persistência
 * JpaRepository - Herda métodos CRUD prontos
 */
@Repository
public interface ContaRepository extends JpaRepository<Conta, Long> {

    /**
     * BUSCAR COM FILTROS E PAGINAÇÃO
     * Spring Data JPA cria implementação automática baseada no nome:
     * - findBy: Busca por...
     * - DataVencimentoBetween: data entre X e Y
     * - And: E (conjunção)
     * - DescricaoContainingIgnoreCase: contém texto (case insensitive)
     */
    Page<Conta> findByDataVencimentoBetweenAndDescricaoContainingIgnoreCase(
            LocalDate inicio,
            LocalDate fim,
            String descricao,
            Pageable pageable);

    /**
     * SOMAR VALOR PAGO POR PERÍODO
     * @Query - JPQL personalizada
     * COALESCE - Retorna 0 se não houver registros
     * SUM - Soma dos valores
     */
    @Query("SELECT COALESCE(SUM(c.valor), 0) FROM Conta c WHERE c.situacao = 'PAGO' AND c.dataPagamento BETWEEN :inicio AND :fim")
    BigDecimal somarValorPagoPorPeriodo(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);
}