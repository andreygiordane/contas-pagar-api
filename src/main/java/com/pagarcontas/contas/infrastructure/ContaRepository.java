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


@Repository
public interface ContaRepository extends JpaRepository<Conta, Long> {


    Page<Conta> findByDataVencimentoBetweenAndDescricaoContainingIgnoreCase(
            LocalDate inicio,
            LocalDate fim,
            String descricao,
            Pageable pageable);


    @Query("SELECT COALESCE(SUM(c.valor), 0) FROM Conta c WHERE c.situacao = 'PAGO' AND c.dataPagamento BETWEEN :inicio AND :fim")
    BigDecimal somarValorPagoPorPeriodo(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim);
}