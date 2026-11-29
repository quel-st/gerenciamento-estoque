
package com.projeto.model;

// Importa o tipo utilizado para armazenar a data e hora com fuso horário.
import java.time.OffsetDateTime;

// Importa o tipo UUID, utilizado para identificadores únicos.
import java.util.UUID;

// Importações das anotações do JPA para mapear a classe ao banco de dados.
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// @Entity informa ao JPA que esta classe representa uma tabela do banco.
@Entity

// @Table define o nome exato da tabela que será utilizada no Supabase.
@Table(name = "movimentacao")
public class Movimentacao {

    // @Id identifica o atributo que será a chave primária da tabela.
    @Id

    // Gera automaticamente um UUID para identificar cada movimentação.
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // @ManyToOne indica que várias movimentações podem pertencer a um produto.
    @ManyToOne

    // @JoinColumn define a coluna que faz a ligação com a tabela produto.
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    // @Column mapeia o atributo para a coluna tipo no banco.
    // Armazena se a movimentação é uma ENTRADA ou SAIDA.
    @Column(name = "tipo", nullable = false)
    private String tipo;

    // Armazena a quantidade de unidades movimentadas.
    // Não permite que esse campo seja nulo.
    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    // Armazena a data e hora em que a movimentação foi realizada.
    // O banco de dados é responsável por preencher esse campo.
    // insertable e updatable false impedem que o JPA altere essa coluna.
    @Column(
        name = "data_movimentacao",
        insertable = false,
        updatable = false
    )
    private OffsetDateTime dataMovimentacao;

    // Retorna o identificador único da movimentação.
    public UUID getId() {
        return id;
    }

    // Define o identificador da movimentação.
    public void setId(UUID id) {
        this.id = id;
    }

    // Retorna o produto relacionado à movimentação.
    public Produto getProduto() {
        return produto;
    }

    // Define qual produto está sendo movimentado.
    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    // Retorna o tipo da movimentação: ENTRADA ou SAIDA.
    public String getTipo() {
        return tipo;
    }

    // Define o tipo da movimentação.
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    // Retorna a quantidade movimentada.
    public Integer getQuantidade() {
        return quantidade;
    }

    // Define a quantidade que será movimentada.
    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    // Retorna a data e hora registrada pelo banco.
    public OffsetDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }

    // Permite definir a data da movimentação, caso necessário.
    public void setDataMovimentacao(OffsetDateTime dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }
}


