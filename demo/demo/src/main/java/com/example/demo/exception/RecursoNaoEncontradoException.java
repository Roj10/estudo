package com.example.demo.exception;

/*
 * EXCEÇÃO PRÓPRIA: "o registro procurado não existe".
 *
 * Como funciona o caminho:
 *   AlunoService.buscarEntidade(99) não acha nada
 *     -> throw new RecursoNaoEncontradoException("Aluno com id 99 não encontrado")
 *     -> a exceção "sobe": sai do service, passa pelo controller (que não trata)
 *     -> o GlobalExceptionHandler pega e responde HTTP 404 com JSON.
 *
 * extends RuntimeException = exceção "não verificada": não precisa de
 * "throws" na assinatura nem de try/catch em quem chama.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem); // guarda a mensagem; depois é lida com ex.getMessage()
    }
}
