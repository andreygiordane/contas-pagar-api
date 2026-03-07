package com.pagarcontas.contas.application;

import com.pagarcontas.contas.domain.Conta;
import com.pagarcontas.contas.api.dto.ContaRequestDTO;
import com.pagarcontas.contas.api.dto.ContaResponseDTO;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class ContaServiceTest {

    @Mock
    private ContaRepository repository;

    @InjectMocks
    private ContaService service;


    @Test
    public void deveCriarContaComSucesso() {
        // Arrange
        ContaRequestDTO dto = new ContaRequestDTO();
        dto.setDescricao("Internet");
        dto.setValor(new BigDecimal("150.00"));
        dto.setDataVencimento(LocalDate.now().plusDays(10));
        
        Conta contaSalva = new Conta();
        contaSalva.setId(1L);
        contaSalva.setDescricao(dto.getDescricao());
        contaSalva.setValor(dto.getValor());
        contaSalva.setDataVencimento(dto.getDataVencimento());
        contaSalva.setSituacao(Conta.Situacao.PENDENTE);

        when(repository.save(any(Conta.class))).thenReturn(contaSalva);

        // Act
        ContaResponseDTO resultado = service.criar(dto);

        // Assert
        assertNotNull(resultado);
        assertEquals(Conta.Situacao.PENDENTE, resultado.getSituacao());
        verify(repository, times(1)).save(any(Conta.class));
    }


    @Test
    public void deveLancarErroAoCriarComValorZero() {
        ContaRequestDTO dto = new ContaRequestDTO();
        dto.setDescricao("Teste");
        dto.setValor(BigDecimal.ZERO);
        dto.setDataVencimento(LocalDate.now());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.criar(dto)
        );
        assertTrue(exception.getMessage().contains("valor"));
    }


    @Test
    public void devePagarContaComSucesso() {
        Conta conta = new Conta();
        conta.setId(1L);
        conta.setSituacao(Conta.Situacao.PENDENTE);
        when(repository.findById(1L)).thenReturn(Optional.of(conta));
        when(repository.save(any(Conta.class))).thenReturn(conta);

        ContaResponseDTO resultado = service.pagarConta(1L);

        assertEquals(Conta.Situacao.PAGO, resultado.getSituacao());
    }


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