package com.example.produtos.exception;

// "O registro procurado não existe" -> o GlobalExceptionHandler transforma em HTTP 404
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
