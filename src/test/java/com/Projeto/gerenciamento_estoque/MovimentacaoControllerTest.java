
package com.Projeto.gerenciamento_estoque;

import com.projeto.controller.MovimentacaoController;
import com.projeto.model.Movimentacao;
import com.projeto.model.Produto;
import com.projeto.service.MovimentacaoService;
import org.springframework.test.context.ContextConfiguration;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = MovimentacaoController.class)
@ContextConfiguration(classes = MovimentacaoController.class)
class MovimentacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovimentacaoService movimentacaoService;

    // Cria uma movimentação simulada para os testes.
    private Movimentacao criarMovimentacao(
            UUID id,
            UUID produtoId,
            String tipo,
            Integer quantidade) {

        Produto produto = mock(Produto.class);

        when(produto.getId()).thenReturn(produtoId);

        Movimentacao movimentacao = new Movimentacao();

        movimentacao.setId(id);
        movimentacao.setProduto(produto);
        movimentacao.setTipo(tipo);
        movimentacao.setQuantidade(quantidade);
        movimentacao.setDataMovimentacao(
            OffsetDateTime.parse("2026-11-29T10:00:00-03:00")
        );

        return movimentacao;
    }

    // TESTE 1:
    // Verifica se a API lista todas as movimentações.
    @Test
    void deveListarTodasMovimentacoesPelaApi() throws Exception {

        UUID produtoId = UUID.randomUUID();

        List<Movimentacao> movimentacoes = List.of(
            criarMovimentacao(
                UUID.randomUUID(), produtoId, "ENTRADA", 10
            ),
            criarMovimentacao(
                UUID.randomUUID(), produtoId, "SAIDA", 3
            )
        );

        when(movimentacaoService.listarTodas())
            .thenReturn(movimentacoes);

        mockMvc.perform(get("/movimentacoes"))

            .andExpect(status().isOk())

            .andExpect(jsonPath("$.length()").value(2))

            .andExpect(jsonPath("$[0].tipo").value("ENTRADA"))

            .andExpect(jsonPath("$[0].quantidade").value(10))

            .andExpect(jsonPath("$[1].tipo").value("SAIDA"))

            .andExpect(jsonPath("$[1].quantidade").value(3));
    }

    // TESTE 2:
    // Verifica se a API registra uma movimentação.
    @Test
    void deveRegistrarMovimentacaoPelaApi() throws Exception {

        UUID produtoId = UUID.randomUUID();
        UUID movimentacaoId = UUID.randomUUID();

        Movimentacao movimentacao = criarMovimentacao(
            movimentacaoId, produtoId, "ENTRADA", 5
        );

        when(movimentacaoService.registrar(
            eq(produtoId),
            eq("ENTRADA"),
            eq(5)
        )).thenReturn(movimentacao);

        mockMvc.perform(post("/movimentacoes")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "produtoId": "%s",
                    "tipo": "ENTRADA",
                    "quantidade": 5
                }
                """.formatted(produtoId)))

            .andExpect(status().isCreated())

            .andExpect(jsonPath("$.id").value(movimentacaoId.toString()))

            .andExpect(jsonPath("$.produtoId").value(produtoId.toString()))

            .andExpect(jsonPath("$.tipo").value("ENTRADA"))

            .andExpect(jsonPath("$.quantidade").value(5));

        verify(movimentacaoService).registrar(
            produtoId, "ENTRADA", 5
        );
    }

    // TESTE 3:
    // Verifica se a API consulta o histórico de um produto.
    @Test
    void deveListarMovimentacoesPorProduto() throws Exception {

        UUID produtoId = UUID.randomUUID();

        List<Movimentacao> movimentacoes = List.of(
            criarMovimentacao(
                UUID.randomUUID(), produtoId, "ENTRADA", 15
            )
        );

        when(movimentacaoService.listarPorProduto(produtoId))
            .thenReturn(movimentacoes);

        mockMvc.perform(
            get("/movimentacoes/produto/" + produtoId)
        )

            .andExpect(status().isOk())

            .andExpect(jsonPath("$.length()").value(1))

            .andExpect(jsonPath("$[0].tipo").value("ENTRADA"))

            .andExpect(jsonPath("$[0].quantidade").value(15));

        verify(movimentacaoService).listarPorProduto(produtoId);
    }

    // TESTE 4:
    // Verifica se a API retorna HTTP 400 para dados inválidos.
    @Test
    void deveRetornarErro400ParaDadosInvalidos() throws Exception {

        UUID produtoId = UUID.randomUUID();

        when(movimentacaoService.registrar(
            eq(produtoId),
            eq("SAIDA"),
            eq(10)
        )).thenThrow(
            new IllegalArgumentException(
                "Estoque insuficiente para realizar a saída."
            )
        );

        mockMvc.perform(post("/movimentacoes")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "produtoId": "%s",
                    "tipo": "SAIDA",
                    "quantidade": 10
                }
                """.formatted(produtoId)))

            .andExpect(status().isBadRequest())

            .andExpect(jsonPath("$.erro")
                .value("Estoque insuficiente para realizar a saída."));
    }

    // TESTE 5:
    // Verifica se a API retorna HTTP 404 para produto inexistente.
    @Test
    void deveRetornarErro404ParaProdutoNaoEncontrado() throws Exception {

        UUID produtoId = UUID.randomUUID();

        when(movimentacaoService.listarPorProduto(produtoId))
            .thenThrow(
                new NoSuchElementException("Produto não encontrado.")
            );

        mockMvc.perform(
            get("/movimentacoes/produto/" + produtoId)
        )

            .andExpect(status().isNotFound())

            .andExpect(jsonPath("$.erro")
                .value("Produto não encontrado."));
    }
}

