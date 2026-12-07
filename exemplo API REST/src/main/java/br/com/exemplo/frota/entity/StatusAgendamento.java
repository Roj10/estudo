package br.com.exemplo.frota.entity;

// "enum" = lista FECHADA de valores possíveis.
// Com ele, o status nunca vira algo como "agendadoo" por erro de digitação:
// o Java só aceita exatamente estes três valores.
public enum StatusAgendamento {
    AGENDADO,   // status inicial de todo agendamento novo
    CANCELADO,  // depois que alguém chama /cancelamento
    CONCLUIDO   // agendamento que já aconteceu (não pode ser cancelado)
}
