package com.pagarcontas.contas.application;

import com.pagarcontas.contas.domain.Conta;
import com.pagarcontas.contas.infrastructure.ContaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * TESTE UNITÁRIO: CONTA SERVICE
 *
 * @ExtendWith - Habilita Mockito no JUnit 5
 */
@ExtendWith(MockitoExtension.class)
public class ContaServiceTest {

    @Mock
    private ContaRepository repository;

    @InjectMocks
    private ContaService service;

    /**
     * TESTE 1: Criar conta com sucesso
     */
    @Test
    public void deveCriarContaComSucesso() {
        // Arrange
        Conta conta = new Conta();
        conta.setDescricao("Internet");
        conta.setValor(new BigDecimal("150.00"));
        conta.setDataVencimento(LocalDate.now().plusDays(10));
        when(repository.save(any(Conta.class))).thenReturn(conta);

        // Act
        Conta resultado = service.criar(conta);

        // Assert
        assertNotNull(resultado);
        assertEquals(Conta.Situacao.PENDENTE, resultado.getSituacao());
        verify(repository, times(1)).save(any(Conta.class));
    }

    /**
     * TESTE 2: Erro ao criar com valor zero
     */
    @Test
    public void deveLancarErroAoCriarComValorZero() {
        Conta conta = new Conta();
        conta.setDescricao("Teste");
        conta.setValor(BigDecimal.ZERO);
        conta.setDataVencimento(LocalDate.now());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.criar(conta)
        );
        assertTrue(exception.getMessage().contains("valor"));
    }

    /**
     * TESTE 3: Pagar conta com sucesso
     */
    @Test
    public void devePagarContaComSucesso() {
        Conta conta = new Conta();
        conta.setId(1L);
        conta.setSituacao(Conta.Situacao.PENDENTE);
        when(repository.findById(1L)).thenReturn(Optional.of(conta));
        when(repository.save(any(Conta.class))).thenReturn(conta);

        Conta resultado = service.pagarConta(1L);

        assertEquals(Conta.Situacao.PAGO, resultado.getSituacao());
    }

    /**
     * TESTE 4: Erro ao pagar conta inexistente
     */
    @Test
    public void deveLancarErroAoPagarContaInexistente() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.pagarConta(999L)
        );
        assertTrue(exception.getMessage().contains("não encontrada"));
    }
}