package br.com.exemplo.frota.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// DTO de ENTRADA (Request): o "formulário" que o cliente ENVIA para cadastrar um veículo.
// Não tem "id", porque quem gera o id é o banco.
//
// "record" = classe curta só para carregar dados. O Java cria sozinho
// construtor e getters (sem o "get": dados.modelo(), e não dados.getModelo()).
//
// As anotações abaixo são as VALIDAÇÕES. Elas só funcionam porque o controller
// usa @Valid. Se alguma falhar, a API devolve 400 com a mensagem escrita aqui.
public record VeiculoRequest(

        // @NotBlank: não aceita null, "" nem "   " (só espaços). Use em textos.
        @NotBlank(message = "O modelo é obrigatório")
        String modelo,

        @NotBlank(message = "A placa é obrigatória")
        String placa,

        // @NotNull: não aceita null (use em números, datas, booleanos).
        // @Positive: só aceita valores maiores que zero.
        @NotNull(message = "A capacidade é obrigatória")
        @Positive(message = "A capacidade deve ser maior que zero")
        Integer capacidade,

        @NotNull(message = "Informe se o veículo está ativo")
        Boolean ativo
) {
}
