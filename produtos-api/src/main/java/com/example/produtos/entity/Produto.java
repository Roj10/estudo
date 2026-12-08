package com.example.produtos.entity;

import java.math.BigDecimal;

/*
 * =====================================================================
 *  ENTITY (modelo)  ->  representa um Produto dentro do sistema
 * =====================================================================
 *  Num projeto COM banco, esta classe teria @Entity, @Table, @Id...
 *  e cada objeto seria uma linha da tabela.
 *  Aqui, SEM banco, é uma classe Java comum: os objetos ficam guardados
 *  na memória pelo ProdutoRepository.
 *
 *  Quem usa: Repository (guarda) e Service (cria/altera).
 *  Quem NÃO usa: o Controller -> para fora sai sempre o ProdutoResponseDTO.
 * =====================================================================
 */
public class Produto {

    private Long id;               // gerado pelo Repository (1, 2, 3...)
    private String nome;
    private BigDecimal preco;      // BigDecimal: o tipo certo para dinheiro (double tem erro de arredondamento)
    private Integer quantidade;    // estoque

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}
