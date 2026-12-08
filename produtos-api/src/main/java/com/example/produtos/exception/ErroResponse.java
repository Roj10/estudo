package com.example.produtos.exception;

import java.time.Instant;
import java.util.Map;

/*
 * Formato padrão de TODAS as respostas de erro:
 * { "timestamp": "...", "status": 404, "erro": "Not Found",
 *   "mensagem": "Produto com id 9 não encontrado", "caminho": "/produtos/9", "campos": null }
 * "campos" só vem preenchido em erro de validação (400).
 */
public record ErroResponse(String timestamp, int status, String erro,
                           String mensagem, String caminho, Map<String, String> campos) {

    public static ErroResponse of(int status, String erro, String mensagem, String caminho) {
        return new ErroResponse(Instant.now().toString(), status, erro, mensagem, caminho, null);
    }

    public static ErroResponse of(int status, String erro, String mensagem, String caminho,
                                  Map<String, String> campos) {
        return new ErroResponse(Instant.now().toString(), status, erro, mensagem, caminho, campos);
    }
}
