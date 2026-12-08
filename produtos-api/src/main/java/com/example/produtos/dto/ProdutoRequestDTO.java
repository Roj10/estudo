package com.example.produtos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/*
 * =====================================================================
 *  DTO DE ENTRADA - POST e PUT /produtos
 * =====================================================================
 *  DE ONDE VEM: do corpo JSON da requisição. Ex.:
 *      { "nome": "Teclado", "preco": 150.90, "quantidade": 10 }
 *  O Spring (Jackson) chama setNome, setPreco, setQuantidade.
 *  -> as chaves do JSON têm que ter o MESMO nome dos atributos.
 *
 *  POR QUE NÃO RECEBER A ENTIDADE PRODUTO DIRETO? (o "DTO para segurança" do vídeo)
 *   - O cliente NÃO pode escolher o id (quem gera é o sistema). Aqui nem existe id.
 *   - A validação fica aqui, separada do modelo.
 *   - Se o modelo mudar, o "contrato" da API não muda junto.
 *
 *  VALIDAÇÃO: só funciona porque o controller usa @Valid.
 *  Se falhar -> GlobalExceptionHandler -> HTTP 400 com os campos errados.
 * =====================================================================
 */
public class ProdutoRequestDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    @NotNull(message = "O preço é obrigatório")
    @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "O preço deve ter no máximo 2 casas decimais")
    private BigDecimal preco;

    @NotNull(message = "A quantidade é obrigatória")
    @Min(value = 0, message = "A quantidade não pode ser negativa")
    private Integer quantidade;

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
