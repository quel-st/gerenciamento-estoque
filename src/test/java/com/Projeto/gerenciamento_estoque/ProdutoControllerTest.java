
package com.Projeto.gerenciamento_estoque;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import org.springframework.http.MediaType;

import com.projeto.controller.ProdutoController;
import com.projeto.service.ProdutoService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService produtoService;

    // TESTE DE INTEGRAÇÃO 1:
    // Verifica se a requisição GET /produtos chega ao Controller
    // e retorna corretamente a lista de produtos em formato JSON.
    @Test
    void deveListarProdutosPelaApi() throws Exception {

        // Simula os produtos retornados pelo Service.
        when(produtoService.listar()).thenReturn(
            List.of(
                Map.of(
                    "nome", "Teclado",
                    "preco", 100.00,
                    "qtd", 5
                ),
                Map.of(
                    "nome", "Mouse",
                    "preco", 50.00,
                    "qtd", 10
                )
            )
        );

        // Envia uma requisição GET para a API.
        mockMvc.perform(get("/produtos"))

            // Verifica se a API respondeu com HTTP 200.
            .andExpect(status().isOk())

            // Verifica se o primeiro produto foi retornado corretamente.
            .andExpect(jsonPath("$[0].nome").value("Teclado"))

            // Verifica se o segundo produto foi retornado corretamente.
            .andExpect(jsonPath("$[1].nome").value("Mouse"));
    }


    // TESTE DE INTEGRAÇÃO 2:
    // Verifica se a API consegue buscar um produto pelo seu ID.
    @Test
    void deveBuscarProdutoPeloId() throws Exception {

        UUID id = UUID.randomUUID();

        // Simula o produto retornado pelo Service.
        when(produtoService.buscar(id)).thenReturn(
            Map.of(
                "id", id,
                "nome", "Teclado",
                "preco", 100.00,
                "qtd", 5
            )
        );

        // Envia uma requisição GET para buscar o produto.
        mockMvc.perform(get("/produtos/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Teclado"));
    }

    // TESTE DE INTEGRAÇÃO 3:
    // Verifica se a API consegue cadastrar um produto.
    @Test
    void deveCadastrarProdutoPelaApi() throws Exception {

        UUID id = UUID.randomUUID();

        // Simula o retorno do cadastro realizado pelo Service.
        when(produtoService.criar(
            eq("Teclado"),
            eq(new BigDecimal("100.00")),
            eq(5)
        )).thenReturn(
            Map.of(
                "id", id,
                "nome", "Teclado",
                "preco", 100.00,
                "qtd", 5
            )
        );

        // Envia os dados do produto em formato JSON.
        mockMvc.perform(post("/produtos")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "nome": "Teclado",
                    "preco": 100.00,
                    "qtd": 5
                }
                """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nome").value("Teclado"));
    }

    // TESTE DE INTEGRAÇÃO 4:
    // Verifica se a API consegue atualizar um produto existente.
    @Test
    void deveAtualizarProdutoPelaApi() throws Exception {

        UUID id = UUID.randomUUID();

        // Simula o produto atualizado retornado pelo Service.
        when(produtoService.atualizar(
            eq(id),
            eq("Teclado Gamer"),
            eq(new BigDecimal("150.00")),
            eq(8)
        )).thenReturn(
            Map.of(
                "id", id,
                "nome", "Teclado Gamer",
                "preco", 150.00,
                "qtd", 8
            )
        );

        // Envia uma requisição PUT com os novos dados.
        mockMvc.perform(put("/produtos/" + id)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "nome": "Teclado Gamer",
                    "preco": 150.00,
                    "qtd": 8
                }
                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Teclado Gamer"));
    }

    // TESTE DE INTEGRAÇÃO 5:
    // Verifica se a API consegue excluir um produto.
    @Test
    void deveExcluirProdutoPelaApi() throws Exception {

        UUID id = UUID.randomUUID();

        // Envia uma requisição DELETE para excluir o produto.
        mockMvc.perform(delete("/produtos/" + id))

            // Verifica se a API retornou HTTP 204 (sem conteúdo).
            .andExpect(status().isNoContent());

        // Confirma se o Controller chamou o método de exclusão do Service.
        verify(produtoService).excluir(id);
    }

}

