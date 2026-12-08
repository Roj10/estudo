package com.example.produtos.exception;

// "Uma regra de negócio foi violada" (ex.: nome repetido) -> HTTP 409
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
