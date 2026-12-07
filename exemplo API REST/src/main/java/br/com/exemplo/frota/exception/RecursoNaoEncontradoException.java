package br.com.exemplo.frota.exception;

// Exceção própria para "não encontrei o que você pediu" (veículo ou agendamento inexistente).
// O TratadorDeErros transforma esta exceção em resposta HTTP 404 Not Found.
//
// "extends RuntimeException": exceção não verificada, ou seja,
// não obriga a escrever "throws" na assinatura de cada método que a lança.
public class RecursoNaoEncontradoException extends RuntimeException {

    // Construtor: recebe a mensagem de erro e repassa para a classe mãe (super).
    // Depois, e.getMessage() devolve esse texto.
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
