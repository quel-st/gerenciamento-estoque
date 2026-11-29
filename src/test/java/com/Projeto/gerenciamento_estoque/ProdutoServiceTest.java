
package com.Projeto.gerenciamento_estoque;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import com.projeto.service.ProdutoService;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.NoSuchElementException;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import static org.mockito.Mockito.verify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

    class ProdutoServiceTest {

    private JdbcTemplate jdbcTemplate;
    private ProdutoService produtoService;

    // Prepara os objetos necessários antes da execução de cada teste.
    // O JdbcTemplate é simulado para não precisar acessar o banco de dados.
    @BeforeEach
    void configurar() {
        jdbcTemplate = mock(JdbcTemplate.class);
        produtoService = new ProdutoService(jdbcTemplate);
    }

    // TESTE 1:
    // Verifica se o sistema impede o cadastro de um produto
    // quando o campo nome está vazio.
    @Test
    void naoDeveCadastrarProdutoSemNome() {

        // Espera que o sistema lance uma exceção de argumento inválido.
        assertThrows(IllegalArgumentException.class, () ->
            produtoService.criar("", new BigDecimal("10.00"), 5)
        );

        // Verifica se nenhuma operação foi enviada ao banco de dados.
        verifyNoInteractions(jdbcTemplate);
    }

    // TESTE 2:
    // Verifica se o sistema impede o cadastro de um produto
    // com preço negativo.
    @Test
    void naoDeveCadastrarProdutoComPrecoNegativo() {

        // Espera que o sistema rejeite o preço negativo.
        assertThrows(IllegalArgumentException.class, () ->
            produtoService.criar(
                "Teclado",
                new BigDecimal("-10.00"),
                5
            )
        );

        // Confirma que o banco de dados não foi acionado.
        verifyNoInteractions(jdbcTemplate);
    }

    // TESTE 3:
    // Verifica se o sistema impede o cadastro de um produto
    // com quantidade negativa em estoque.
    @Test
    void naoDeveCadastrarProdutoComQuantidadeNegativa() {

        // Espera que o sistema rejeite a quantidade negativa.
        assertThrows(IllegalArgumentException.class, () ->
            produtoService.criar(
                "Teclado",
                new BigDecimal("100.00"),
                -5
            )
        );

        // Confirma que nenhuma operação foi realizada no banco.
        verifyNoInteractions(jdbcTemplate);
    }


    // TESTE 4:
    // Verifica se o sistema consegue cadastrar um produto corretamente.
    @Test
    void deveCadastrarProdutoComDadosValidos() {

        UUID id = UUID.randomUUID();

        Map<String, Object> produtoEsperado = Map.of(
            "id", id,
            "nome", "Teclado",
            "preco", new BigDecimal("100.00"),
            "qtd", 5
        );

        // Simula o retorno do banco após o cadastro.
        when(jdbcTemplate.queryForMap(
            any(String.class),
            any(Object[].class)
        )).thenReturn(produtoEsperado);

        // Executa o cadastro com dados válidos.
        Map<String, Object> resultado = produtoService.criar(
            "Teclado",
            new BigDecimal("100.00"),
            5
        );

        // Verifica se o produto retornado contém os dados esperados.
        assertEquals("Teclado", resultado.get("nome"));
        assertEquals(5, resultado.get("qtd"));
    }

    // TESTE 5:
    // Verifica se o sistema consegue listar os produtos cadastrados.
    @Test
    void deveListarProdutos() {

        List<Map<String, Object>> produtosEsperados = List.of(
            Map.of("nome", "Teclado", "qtd", 5),
            Map.of("nome", "Mouse", "qtd", 10)
        );

        // Simula a consulta que retorna a lista de produtos.
        when(jdbcTemplate.queryForList(any(String.class)))
            .thenReturn(produtosEsperados);

        // Executa a listagem.
        List<Map<String, Object>> resultado = produtoService.listar();

        // Verifica se a quantidade de produtos retornados está correta.
        assertEquals(2, resultado.size());
    }

    // TESTE 6:
    // Verifica se o sistema consegue buscar um produto pelo ID.
    @Test
    void deveBuscarProdutoPorId() {

        UUID id = UUID.randomUUID();

        Map<String, Object> produtoEsperado = Map.of(
            "id", id,
            "nome", "Teclado",
            "qtd", 5
        );

        // Simula o retorno da consulta pelo ID.
        when(jdbcTemplate.queryForMap(any(String.class), eq(id)))
            .thenReturn(produtoEsperado);

        // Executa a busca.
        Map<String, Object> resultado = produtoService.buscar(id);

        // Confirma se o produto encontrado é o esperado.
        assertEquals(id, resultado.get("id"));
        assertEquals("Teclado", resultado.get("nome"));
    }

    // TESTE 7:
    // Verifica se o sistema consegue atualizar um produto existente.
    @Test
    void deveAtualizarProduto() {

        UUID id = UUID.randomUUID();

        Map<String, Object> produtoEsperado = Map.of(
            "id", id,
            "nome", "Teclado Gamer",
            "preco", new BigDecimal("150.00"),
            "qtd", 8
        );

        // Simula a atualização de um registro no banco.
        when(jdbcTemplate.update(
            any(String.class),
            any(Object[].class)
        )).thenReturn(1);

        // Simula a consulta do produto após a atualização.
        when(jdbcTemplate.queryForMap(any(String.class), eq(id)))
            .thenReturn(produtoEsperado);

        // Executa a atualização.
        Map<String, Object> resultado = produtoService.atualizar(
            id,
            "Teclado Gamer",
            new BigDecimal("150.00"),
            8
        );

        // Verifica se os dados atualizados foram retornados.
        assertEquals("Teclado Gamer", resultado.get("nome"));
        assertEquals(8, resultado.get("qtd"));
    }

    // TESTE 8:
    // Verifica se o sistema consegue excluir um produto existente.
    @Test
    void deveExcluirProduto() {

        UUID id = UUID.randomUUID();

        // Simula a exclusão de um registro no banco.
        when(jdbcTemplate.update(any(String.class), eq(id)))
            .thenReturn(1);

        // Executa a exclusão.
        produtoService.excluir(id);

        // Verifica se o banco foi acionado para excluir o produto.
        verify(jdbcTemplate).update(any(String.class), eq(id));
    }


    // TESTE 9:
    // Verifica se o sistema informa quando um produto não é encontrado.
    @Test
    void naoDeveBuscarProdutoInexistente() {

        UUID id = UUID.randomUUID();

        // Simula uma consulta sem resultado no banco de dados.
        when(jdbcTemplate.queryForMap(any(String.class), eq(id)))
            .thenThrow(new EmptyResultDataAccessException(1));

        // Verifica se o Service transforma o erro em produto não encontrado.
        assertThrows(NoSuchElementException.class, () ->
            produtoService.buscar(id)
        );
    }

    // TESTE 10:
    // Verifica se o sistema impede a atualização de um produto inexistente.
    @Test
    void naoDeveAtualizarProdutoInexistente() {

        UUID id = UUID.randomUUID();

        // Simula que nenhum registro foi atualizado.
        when(jdbcTemplate.update(any(String.class), any(Object[].class)))
            .thenReturn(0);

        // Verifica se o sistema informa que o produto não existe.
        assertThrows(NoSuchElementException.class, () ->
            produtoService.atualizar(
                id,
                "Teclado",
                new BigDecimal("100.00"),
                5
            )
        );
    }

    // TESTE 11:
    // Verifica se o sistema impede a exclusão de um produto inexistente.
    @Test
    void naoDeveExcluirProdutoInexistente() {

        UUID id = UUID.randomUUID();

        // Simula que nenhum produto foi excluído.
        when(jdbcTemplate.update(any(String.class), eq(id)))
            .thenReturn(0);

        // Verifica se o sistema informa que o produto não foi encontrado.
        assertThrows(NoSuchElementException.class, () ->
            produtoService.excluir(id)
        );
    }


}

