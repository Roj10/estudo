package com.example.produtos.dto;

import com.example.produtos.entity.Produto;

import java.math.BigDecimal;

/*
 * =====================================================================
 *  DTO DE SAÍDA - o que a API DEVOLVE
 * =====================================================================
 *  Vem da entidade Produto (convertida no Service com .de(produto)).
 *  O Spring chama os GETTERS e transforma em JSON:
 *      { "id": 1, "nome": "Teclado", "preco": 150.90, "quantidade": 10 }
 *  Sem setters: depois de criado, ninguém altera.
 * =====================================================================
 */
public class ProdutoResponseDTO {

    private final Long id;
    private final String nome;
    private final BigDecimal preco;
    private final Integer quantidade;

    public ProdutoResponseDTO(Long id, String nome, BigDecimal preco, Integer quantidade) {
        this.id = id;
        this.nome = nome;
        this.preco = preco;
        this.quantidade = quantidade;
    }

    // Converte entidade -> DTO num lugar só
    public static ProdutoResponseDTO de(Produto produto) {
        return new ProdutoResponseDTO(produto.getId(), produto.getNome(),
                produto.getPreco(), produto.getQuantidade());
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Integer getQuantidade() {
        return quantidade;
    }
}
