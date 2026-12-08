package com.example.demo.exception;

/*
 * EXCEÇÃO PRÓPRIA: "uma regra de negócio foi violada".
 * Exemplo: cadastrar um usuário com e-mail que já existe.
 *
 * Caminho: UsuarioService lança -> GlobalExceptionHandler -> HTTP 409 Conflict.
 * (409 = o pedido é válido, mas conflita com o estado atual dos dados)
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
