
package com.Projeto.gerenciamento_estoque;

import com.projeto.model.Movimentacao;
import com.projeto.model.Produto;
import com.projeto.repository.MovimentacaoRepository;
import com.projeto.service.MovimentacaoService;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.never;

class MovimentacaoServiceTest {

    private MovimentacaoRepository movimentacaoRepository;
    private JdbcTemplate jdbcTemplate;
    private EntityManager entityManager;
    private MovimentacaoService movimentacaoService;

    private UUID produtoId;
    private Produto produto;

    // Prepara os objetos antes de cada teste.
    @BeforeEach
    void configurar() {

        movimentacaoRepository = mock(MovimentacaoRepository.class);
        jdbcTemplate = mock(JdbcTemplate.class);
        entityManager = mock(EntityManager.class);

        movimentacaoService = new MovimentacaoService(
            movimentacaoRepository,
            jdbcTemplate
        );

        // Injeta o EntityManager simulado no Service.
        ReflectionTestUtils.setField(
            movimentacaoService,
            "entityManager",
            entityManager
        );

        produtoId = UUID.randomUUID();
        produto = mock(Produto.class);

        when(entityManager.getReference(Produto.class, produtoId))
            .thenReturn(produto);
    }

    // TESTE 1:
    // Verifica se o sistema registra uma entrada corretamente.
    @Test
    void deveRegistrarEntrada() {

        // Simula um estoque atual de 10 unidades.
        when(jdbcTemplate.queryForObject(
            anyString(), eq(Long.class), eq(produtoId)
        )).thenReturn(10L);

        // Simula o salvamento da movimentação.
        when(movimentacaoRepository.saveAndFlush(any(Movimentacao.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Executa uma entrada de 5 unidades.
        Movimentacao resultado = movimentacaoService.registrar(
            produtoId, "ENTRADA", 5
        );

        // Verifica os dados da movimentação.
        assertEquals("ENTRADA", resultado.getTipo());
        assertEquals(5, resultado.getQuantidade());

        // Verifica se o estoque passou de 10 para 15.
        verify(jdbcTemplate).update(
            anyString(), eq(15L), eq(produtoId)
        );

        verify(movimentacaoRepository).saveAndFlush(any(Movimentacao.class));
    }

    // TESTE 2:
    // Verifica se o sistema registra uma saída corretamente.
    @Test
    void deveRegistrarSaida() {

        when(jdbcTemplate.queryForObject(
            anyString(), eq(Long.class), eq(produtoId)
        )).thenReturn(10L);

        when(movimentacaoRepository.saveAndFlush(any(Movimentacao.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Executa uma saída de 3 unidades.
        Movimentacao resultado = movimentacaoService.registrar(
            produtoId, "SAIDA", 3
        );

        assertEquals("SAIDA", resultado.getTipo());
        assertEquals(3, resultado.getQuantidade());

        // Verifica se o estoque passou de 10 para 7.
        verify(jdbcTemplate).update(
            anyString(), eq(7L), eq(produtoId)
        );

        verify(movimentacaoRepository).saveAndFlush(any(Movimentacao.class));
    }

    // TESTE 3:
    // Impede uma saída maior que o estoque disponível.
    @Test
    void naoDeveRegistrarSaidaComEstoqueInsuficiente() {

        when(jdbcTemplate.queryForObject(
            anyString(), eq(Long.class), eq(produtoId)
        )).thenReturn(5L);

        assertThrows(IllegalArgumentException.class, () ->
            movimentacaoService.registrar(produtoId, "SAIDA", 10)
        );

        // Confirma que o estoque não foi alterado.
        verify(jdbcTemplate, never()).update(
            anyString(), any(), any()
        );

        verifyNoInteractions(movimentacaoRepository);
    }

    // TESTE 4:
    // Impede movimentação com quantidade zero.
    @Test
    void naoDeveRegistrarQuantidadeZero() {

        assertThrows(IllegalArgumentException.class, () ->
            movimentacaoService.registrar(produtoId, "ENTRADA", 0)
        );

        verifyNoInteractions(jdbcTemplate);
        verifyNoInteractions(movimentacaoRepository);
    }

    // TESTE 5:
    // Impede movimentação com quantidade negativa.
    @Test
    void naoDeveRegistrarQuantidadeNegativa() {

        assertThrows(IllegalArgumentException.class, () ->
            movimentacaoService.registrar(produtoId, "ENTRADA", -5)
        );

        verifyNoInteractions(jdbcTemplate);
        verifyNoInteractions(movimentacaoRepository);
    }

    // TESTE 6:
    // Impede um tipo de movimentação inválido.
    @Test
    void naoDeveRegistrarTipoInvalido() {

        assertThrows(IllegalArgumentException.class, () ->
            movimentacaoService.registrar(produtoId, "TRANSFERENCIA", 5)
        );

        verifyNoInteractions(jdbcTemplate);
        verifyNoInteractions(movimentacaoRepository);
    }

    // TESTE 7:
    // Impede movimentação sem informar o produto.
    @Test
    void naoDeveRegistrarSemProduto() {

        assertThrows(IllegalArgumentException.class, () ->
            movimentacaoService.registrar(null, "ENTRADA", 5)
        );

        verifyNoInteractions(jdbcTemplate);
        verifyNoInteractions(movimentacaoRepository);
    }

    // TESTE 8:
    // Impede movimentação de um produto inexistente.
    @Test
    void naoDeveRegistrarProdutoInexistente() {

        when(jdbcTemplate.queryForObject(
            anyString(), eq(Long.class), eq(produtoId)
        )).thenThrow(new EmptyResultDataAccessException(1));

        assertThrows(NoSuchElementException.class, () ->
            movimentacaoService.registrar(produtoId, "ENTRADA", 5)
        );

        verify(jdbcTemplate, never()).update(
            anyString(), any(), any()
        );

        verifyNoInteractions(movimentacaoRepository);
    }

    // TESTE 9:
    // Verifica se o sistema lista todas as movimentações.
    @Test
    void deveListarTodasMovimentacoes() {

        List<Movimentacao> movimentacoes = List.of(
            mock(Movimentacao.class),
            mock(Movimentacao.class)
        );

        when(movimentacaoRepository
            .findAllByOrderByDataMovimentacaoDesc())
            .thenReturn(movimentacoes);

        List<Movimentacao> resultado =
            movimentacaoService.listarTodas();

        assertEquals(2, resultado.size());

        verify(movimentacaoRepository)
            .findAllByOrderByDataMovimentacaoDesc();
    }

    // TESTE 10:
    // Verifica se o sistema consulta o histórico de um produto.
    @Test
    void deveListarMovimentacoesPorProduto() {

        when(jdbcTemplate.queryForObject(
            anyString(), eq(Integer.class), eq(produtoId)
        )).thenReturn(1);

        List<Movimentacao> movimentacoes = List.of(
            mock(Movimentacao.class)
        );

        when(movimentacaoRepository
            .findByProduto_IdOrderByDataMovimentacaoDesc(produtoId))
            .thenReturn(movimentacoes);

        List<Movimentacao> resultado =
            movimentacaoService.listarPorProduto(produtoId);

        assertEquals(1, resultado.size());

        verify(movimentacaoRepository)
            .findByProduto_IdOrderByDataMovimentacaoDesc(produtoId);
    }

    // TESTE 11:
    // Impede a consulta do histórico de um produto inexistente.
    @Test
    void naoDeveListarMovimentacoesDeProdutoInexistente() {

        when(jdbcTemplate.queryForObject(
            anyString(), eq(Integer.class), eq(produtoId)
        )).thenReturn(0);

        assertThrows(NoSuchElementException.class, () ->
            movimentacaoService.listarPorProduto(produtoId)
        );

        verifyNoInteractions(movimentacaoRepository);
    }
}
