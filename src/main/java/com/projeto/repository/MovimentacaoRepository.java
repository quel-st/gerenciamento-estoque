
package com.projeto.repository;

// Importa a lista para retornar várias movimentações.
import java.util.List;

// Importa UUID, utilizado para identificar produtos e movimentações.
import java.util.UUID;

// Importa a interface que fornece as operações básicas do banco.
import org.springframework.data.jpa.repository.JpaRepository;

// Importa a entidade que representa a tabela movimentacao.
import com.projeto.model.Movimentacao;

// Repository responsável pelo acesso aos dados de movimentação.
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, UUID> {

    // Busca todas as movimentações de um produto específico.
    // A busca utiliza o ID do produto relacionado à movimentação.
    // Ordena os resultados da data mais recente para a mais antiga.
    List<Movimentacao> findByProduto_IdOrderByDataMovimentacaoDesc(UUID produtoId);

    // Busca todas as movimentações registradas no estoque.
    // Apresenta primeiro as movimentações mais recentes.
    List<Movimentacao> findAllByOrderByDataMovimentacaoDesc();
}
