package br.com.exemplo.frota.exception;

// Exceção própria para "os dados violam uma regra do negócio":
//   - veículo inativo
//   - quantidade de passageiros maior que a capacidade
//   - início igual ou depois do término
// O TratadorDeErros transforma esta exceção em resposta HTTP 400 Bad Request.
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
