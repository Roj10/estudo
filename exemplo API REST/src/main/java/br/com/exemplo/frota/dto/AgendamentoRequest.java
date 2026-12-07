package br.com.exemplo.frota.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

// DTO de ENTRADA para CRIAR (POST) e ATUALIZAR (PUT) um agendamento.
// Repare no que NÃO tem aqui:
//   - "id": gerado pelo banco;
//   - "status": quem define é o sistema (sempre começa AGENDADO);
//   - o objeto veículo inteiro: o veículo vem só pelo ID (veiculoId).
//
// A regra "início antes do término" NÃO está aqui porque compara dois campos;
// ela fica no AgendamentoService.
public record AgendamentoRequest(

        @NotBlank(message = "O nome do motorista é obrigatório")
        String motorista,

        // @Email confere o formato (algo@algo). Ele aceita null,
        // por isso vem junto com @NotBlank para também ser obrigatório.
        @NotBlank(message = "O e-mail do motorista é obrigatório")
        @Email(message = "E-mail em formato inválido")
        String emailMotorista,

        @NotNull(message = "A quantidade de passageiros é obrigatória")
        @Positive(message = "A quantidade de passageiros deve ser maior que zero")
        Integer quantidadePassageiros,

        // LocalDateTime recebe texto no formato "2026-12-10T14:00:00".
        @NotNull(message = "A data e hora de início são obrigatórias")
        LocalDateTime dataHoraInicio,

        @NotNull(message = "A data e hora de término são obrigatórias")
        LocalDateTime dataHoraFim,

        @NotBlank(message = "O destino é obrigatório")
        String destino,

        // O veículo é informado só pelo número do id.
        @NotNull(message = "O veículo é obrigatório")
        Long veiculoId
) {
}
