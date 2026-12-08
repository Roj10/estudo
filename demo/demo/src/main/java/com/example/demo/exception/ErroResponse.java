package com.example.demo.exception;

import java.time.Instant;
import java.util.Map;

/*
 * =====================================================================
 *  FORMATO PADRÃO DE TODAS AS RESPOSTAS DE ERRO
 * =====================================================================
 *  Requisito da entrega: "mensagens de erro compreensíveis e respostas
 *  padronizadas". Qualquer erro da API sai neste formato:
 *
 *  {
 *    "timestamp": "2026-12-08T13:00:00Z",       <- quando aconteceu
 *    "status": 400,                             <- código HTTP
 *    "erro": "Bad Request",                     <- nome do código
 *    "mensagem": "Um ou mais campos estão inválidos",
 *    "caminho": "/alunos",                      <- qual URL foi chamada
 *    "campos": { "nome": "O nome é obrigatório" }  <- só em erro de validação
 *  }
 *
 *  "record" = jeito curto do Java de criar uma classe só de dados:
 *  ele já cria construtor, getters, equals e toString sozinho.
 * =====================================================================
 */
public record ErroResponse(
        String timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        Map<String, String> campos // fica null quando não é erro de validação
) {
    // Atalhos para criar o erro sem precisar passar a data e/ou os campos toda vez
    public static ErroResponse of(int status, String erro, String mensagem, String caminho) {
        return new ErroResponse(Instant.now().toString(), status, erro, mensagem, caminho, null);
    }

    public static ErroResponse of(int status, String erro, String mensagem, String caminho, Map<String, String> campos) {
        return new ErroResponse(Instant.now().toString(), status, erro, mensagem, caminho, campos);
    }
}
