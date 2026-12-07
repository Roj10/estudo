package br.com.exemplo.frota.dto;

import br.com.exemplo.frota.entity.StatusAgendamento;

// DTO de SAÍDA do cancelamento (PATCH /agendamentos/{id}/cancelamento).
// O enunciado pede uma resposta curta, só com id, responsável e novo status:
// { "id": 1, "motorista": "João Pereira", "status": "CANCELADO" }
public record CancelamentoResponse(Long id, String motorista, StatusAgendamento status) {
}
