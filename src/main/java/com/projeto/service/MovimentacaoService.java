
package com.projeto.service;

// Importa a entidade que representa a movimentação.
import com.projeto.model.Movimentacao;

// Importa a entidade Produto.
import com.projeto.model.Produto;

// Importa o Repository responsável por salvar e consultar movimentações.
import com.projeto.repository.MovimentacaoRepository;

// Importa listas para retornar o histórico.
import java.util.List;

// Importa UUID para identificar os produtos.
import java.util.UUID;

// Importa exceção para tratar produto inexistente.
import java.util.NoSuchElementException;

// Importações do Spring para acesso ao banco e gerenciamento da transação.
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Importa o EntityManager para localizar o produto relacionado.
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

// @Service identifica esta classe como responsável pelas regras de negócio.
@Service
public class MovimentacaoService {

    // Repository utilizado para salvar e consultar movimentações.
    private final MovimentacaoRepository movimentacaoRepository;

    // JdbcTemplate utilizado para consultar e atualizar o estoque do produto.
    private final JdbcTemplate jdbcTemplate;

    // EntityManager utilizado para relacionar a movimentação ao produto.
    @PersistenceContext
    private EntityManager entityManager;

    // Construtor responsável por receber as dependências.
    public MovimentacaoService(
            MovimentacaoRepository movimentacaoRepository,
            JdbcTemplate jdbcTemplate) {

        this.movimentacaoRepository = movimentacaoRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // Registra uma entrada ou saída e atualiza o estoque do produto.
    // @Transactional garante que as operações sejam confirmadas juntas.
    @Transactional
    public Movimentacao registrar(
            UUID produtoId,
            String tipo,
            Integer quantidade) {

        // Valida os dados recebidos antes de alterar o estoque.
        validarMovimentacao(produtoId, tipo, quantidade);

        // Consulta o estoque atual e bloqueia a linha durante a transação.
        Long estoqueAtual;

        try {
            estoqueAtual = jdbcTemplate.queryForObject(
                    "SELECT qtd FROM produto WHERE id = ? FOR UPDATE",
                    Long.class,
                    produtoId
            );
        } catch (EmptyResultDataAccessException exception) {
            // Interrompe a operação se o produto não existir.
            throw new NoSuchElementException("Produto não encontrado.");
        }

        // Calcula o novo estoque conforme o tipo de movimentação.
        Long novoEstoque;

        if (tipo.equals("ENTRADA")) {

            // Na entrada, soma a quantidade ao estoque atual.
            novoEstoque = estoqueAtual + quantidade;

        } else {

            // Na saída, verifica se existe quantidade suficiente.
            if (estoqueAtual < quantidade) {
                throw new IllegalArgumentException(
                        "Estoque insuficiente para realizar a saída."
                );
            }

            // Subtrai a quantidade solicitada do estoque.
            novoEstoque = estoqueAtual - quantidade;
        }

        // Atualiza a quantidade disponível na tabela de produtos.
        jdbcTemplate.update(
                "UPDATE produto SET qtd = ? WHERE id = ?",
                novoEstoque,
                produtoId
        );

        // Cria uma nova movimentação para registrar a operação.
        Movimentacao movimentacao = new Movimentacao();

        // Relaciona a movimentação ao produto existente no banco.
        movimentacao.setProduto(
                entityManager.getReference(Produto.class, produtoId)
        );

        // Define se a operação foi uma entrada ou uma saída.
        movimentacao.setTipo(tipo);

        // Define a quantidade movimentada.
        movimentacao.setQuantidade(quantidade);

        // Salva a movimentação e força a gravação no banco de dados.
        Movimentacao movimentacaoSalva = movimentacaoRepository.saveAndFlush(movimentacao);

        // Retorna a movimentação salva.
        return movimentacaoSalva;
    }

    // Retorna todas as movimentações, começando pelas mais recentes.
    public List<Movimentacao> listarTodas() {
        return movimentacaoRepository
                .findAllByOrderByDataMovimentacaoDesc();
    }

    // Retorna o histórico de movimentações de um produto específico.
    public List<Movimentacao> listarPorProduto(UUID produtoId) {

        // Verifica se o produto existe antes de consultar seu histórico.
        Integer produtoExiste = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM produto WHERE id = ?",
                Integer.class,
                produtoId
        );

        if (produtoExiste == null || produtoExiste == 0) {
            throw new NoSuchElementException("Produto não encontrado.");
        }

        // Busca as movimentações relacionadas ao produto.
        return movimentacaoRepository
                .findByProduto_IdOrderByDataMovimentacaoDesc(produtoId);
    }

    // Valida os dados recebidos para impedir movimentações incorretas.
    private void validarMovimentacao(
            UUID produtoId,
            String tipo,
            Integer quantidade) {

        // Verifica se o identificador do produto foi informado.
        if (produtoId == null) {
            throw new IllegalArgumentException(
                    "O identificador do produto é obrigatório."
            );
        }

        // Verifica se o tipo foi informado.
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException(
                    "O tipo da movimentação é obrigatório."
            );
        }

        // Aceita somente ENTRADA ou SAIDA.
        if (!tipo.equals("ENTRADA") && !tipo.equals("SAIDA")) {
            throw new IllegalArgumentException(
                    "O tipo deve ser ENTRADA ou SAIDA."
            );
        }

        // Impede quantidades nulas, zero ou negativas.
        if (quantidade == null || quantidade <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero."
            );
        }
    }
}
