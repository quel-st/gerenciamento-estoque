
package com.projeto.controller;

// Importa o DTO utilizado nas respostas da API.
import com.projeto.controller.dto.MovimentacaoResponseDTO;

// Importa a entidade de movimentação.
import com.projeto.model.Movimentacao;

// Importa o Service responsável pelas regras de negócio.
import com.projeto.service.MovimentacaoService;

// Importa classes para trabalhar com listas e respostas de erro.
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

// Importações para definir o status das respostas HTTP.
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

// Importações para criar os endpoints da API.
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Identifica esta classe como responsável pelas requisições HTTP.
@RestController

// Define o endereço principal dos endpoints de movimentação.
@RequestMapping("/movimentacoes")
public class MovimentacaoController {

    // Service responsável pelas operações de movimentação.
    private final MovimentacaoService movimentacaoService;

    // Recebe o Service por injeção de dependência.
    public MovimentacaoController(MovimentacaoService movimentacaoService) {
        this.movimentacaoService = movimentacaoService;
    }

    // Endpoint POST para registrar uma entrada ou saída.
    @PostMapping
    public ResponseEntity<MovimentacaoResponseDTO> registrar(
            @RequestBody MovimentacaoRequest request) {

        // Executa a operação e as validações no Service.
        Movimentacao movimentacao = movimentacaoService.registrar(
                request.produtoId(),
                request.tipo(),
                request.quantidade()
        );

        // Converte a entidade para DTO antes de retornar à API.
        MovimentacaoResponseDTO resposta =
                MovimentacaoResponseDTO.converter(movimentacao);

        // Retorna HTTP 201 (Created).
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    // Endpoint GET para consultar todas as movimentações.
    @GetMapping
    public List<MovimentacaoResponseDTO> listarTodas() {

        // Busca todas as movimentações e converte cada registro para DTO.
        return movimentacaoService.listarTodas()
                .stream()
                .map(MovimentacaoResponseDTO::converter)
                .toList();
    }

    // Endpoint GET para consultar o histórico de um produto.
    @GetMapping("/produto/{produtoId}")
    public List<MovimentacaoResponseDTO> listarPorProduto(
            @PathVariable UUID produtoId) {

        // Busca as movimentações do produto e converte para DTO.
        return movimentacaoService.listarPorProduto(produtoId)
                .stream()
                .map(MovimentacaoResponseDTO::converter)
                .toList();
    }

    // Trata erros de validação e retorna HTTP 400.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> tratarDadosInvalidos(
            IllegalArgumentException exception) {

        return ResponseEntity.badRequest()
                .body(Map.of("erro", exception.getMessage()));
    }

    // Trata produtos não encontrados e retorna HTTP 404.
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> tratarNaoEncontrado(
            NoSuchElementException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", exception.getMessage()));
    }

    // Representa os dados recebidos no cadastro de movimentação.
    public record MovimentacaoRequest(
            UUID produtoId,
            String tipo,
            Integer quantidade
    ) {
    }
}
