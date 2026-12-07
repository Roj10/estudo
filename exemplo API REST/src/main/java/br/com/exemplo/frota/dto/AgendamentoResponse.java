package br.com.exemplo.frota.dto;

import br.com.exemplo.frota.entity.Agendamento;
import br.com.exemplo.frota.entity.StatusAgendamento;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

// DTO de SAÍDA: o que a API devolve sobre um agendamento.
// Diferente da entrada, aqui aparecem o id, o status e um "resumo" do veículo.
public record AgendamentoResponse(
        Long id,
        String motorista,
        String emailMotorista,
        Integer quantidadePassageiros,

        // @JsonFormat força o formato "2026-12-10T14:00:00".
        // Sem ele, quando os segundos são zero, o Java escreveria "2026-12-10T14:00".
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dataHoraInicio,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dataHoraFim,

        String destino,
        StatusAgendamento status,  // vira texto no JSON: "AGENDADO"
        VeiculoResumo veiculo      // objeto aninhado: "veiculo": { "id":..., "modelo":..., "placa":... }
) {

    // Versão RESUMIDA do veículo, só com o que interessa dentro do agendamento.
    // (Não devolvemos capacidade e ativo aqui porque o enunciado não pede.)
    public record VeiculoResumo(Long id, String modelo, String placa) {
    }

    // Conversor: entidade Agendamento (banco) -> AgendamentoResponse (cliente).
    public static AgendamentoResponse de(Agendamento a) {
        // 1) Monta o resumo do veículo a partir do veículo ligado ao agendamento.
        VeiculoResumo resumo = new VeiculoResumo(
                a.getVeiculo().getId(),
                a.getVeiculo().getModelo(),
                a.getVeiculo().getPlaca());

        // 2) Monta a resposta completa, na mesma ordem dos campos do record.
        return new AgendamentoResponse(
                a.getId(),
                a.getMotorista(),
                a.getEmailMotorista(),
                a.getQuantidadePassageiros(),
                a.getDataHoraInicio(),
                a.getDataHoraFim(),
                a.getDestino(),
                a.getStatus(),
                resumo);
    }
}
