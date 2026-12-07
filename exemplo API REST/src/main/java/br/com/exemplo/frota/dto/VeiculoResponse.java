package br.com.exemplo.frota.dto;

import br.com.exemplo.frota.entity.Veiculo;

// DTO de SAÍDA (Response): o que a API DEVOLVE ao cliente sobre um veículo.
// O cliente nunca vê a entidade; vê só estes campos, convertidos em JSON:
// { "id": 1, "modelo": "...", "placa": "...", "capacidade": 12, "ativo": true }
public record VeiculoResponse(Long id, String modelo, String placa, Integer capacidade, Boolean ativo) {

    // Método "conversor": recebe a entidade (que veio do banco) e monta o DTO (que vai para o cliente).
    // "static" = pode ser chamado sem criar um objeto antes: VeiculoResponse.de(veiculo)
    public static VeiculoResponse de(Veiculo v) {
        return new VeiculoResponse(v.getId(), v.getModelo(), v.getPlaca(), v.getCapacidade(), v.getAtivo());
    }
}
