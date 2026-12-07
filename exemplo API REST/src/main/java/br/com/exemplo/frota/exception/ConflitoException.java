package br.com.exemplo.frota.exception;

// Exceção própria para "o pedido choca com a situação atual do recurso":
//   - horário já ocupado por outro agendamento
//   - tentar cancelar algo que já está cancelado
//   - tentar cancelar algo já concluído
// O TratadorDeErros transforma esta exceção em resposta HTTP 409 Conflict.
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
