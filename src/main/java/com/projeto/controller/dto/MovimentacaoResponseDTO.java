
package com.projeto.controller.dto;

// Importa o tipo utilizado para representar a data e hora.
import java.time.OffsetDateTime;

// Importa UUID para identificar a movimentação e o produto.
import java.util.UUID;

// Importa a entidade que será convertida para DTO.
import com.projeto.model.Movimentacao;

// DTO responsável por definir os dados enviados pela API.
// Evita retornar diretamente entidades e objetos internos do Hibernate.
public record MovimentacaoResponseDTO(

        // Identificador único da movimentação.
        UUID id,

        // Identificador do produto relacionado.
        UUID produtoId,

        // Tipo da movimentação: ENTRADA ou SAIDA.
        String tipo,

        // Quantidade movimentada.
        Integer quantidade,

        // Data e hora em que a movimentação foi registrada.
        OffsetDateTime dataMovimentacao

) {

    // Converte uma entidade Movimentacao para o formato de resposta da API.
    public static MovimentacaoResponseDTO converter(Movimentacao movimentacao) {

        return new MovimentacaoResponseDTO(
                movimentacao.getId(),
                movimentacao.getProduto().getId(),
                movimentacao.getTipo(),
                movimentacao.getQuantidade(),
                movimentacao.getDataMovimentacao()
        );
    }
}
