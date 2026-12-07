-- =====================================================================
-- MIGRATION V1: estrutura inicial do banco (só a tabela de veículos).
-- O Flyway roda este arquivo UMA ÚNICA VEZ, na primeira inicialização.
-- Regra do nome: V + número + DOIS underlines + descrição + .sql
-- NUNCA edite este arquivo depois que ele rodou: crie uma V3, V4...
-- =====================================================================

CREATE TABLE veiculos (
    -- BIGSERIAL: número inteiro grande que o banco gera sozinho (1, 2, 3...).
    -- PRIMARY KEY: identifica cada linha de forma única.
    id          BIGSERIAL    PRIMARY KEY,

    -- Texto de até 100 caracteres. NOT NULL = obrigatório.
    modelo      VARCHAR(100) NOT NULL,

    -- Placa do veículo (texto curto, obrigatório).
    placa       VARCHAR(10)  NOT NULL,

    -- Quantidade máxima de passageiros.
    -- CHECK: o próprio banco recusa valores menores ou iguais a zero.
    capacidade  INTEGER      NOT NULL CHECK (capacidade > 0),

    -- true = aceita novos agendamentos / false = inativo.
    -- DEFAULT TRUE: se ninguém informar, fica ativo.
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE
);
