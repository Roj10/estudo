-- =====================================================================
-- MIGRATION V2: evolução do banco.
-- Cria a tabela de agendamentos e a LIGA à tabela de veículos
-- (relacionamento: um veículo tem vários agendamentos).
-- Roda depois da V1, porque o número da versão é maior.
-- =====================================================================

CREATE TABLE agendamentos (
    -- Identificador gerado automaticamente pelo banco.
    id                      BIGSERIAL    PRIMARY KEY,

    -- Dados do motorista (obrigatórios).
    -- No banco os nomes usam snake_case (email_motorista);
    -- no Java viram camelCase (emailMotorista). O Spring converte sozinho.
    motorista               VARCHAR(100) NOT NULL,
    email_motorista         VARCHAR(150) NOT NULL,

    -- Quantidade de passageiros: obrigatória e maior que zero.
    quantidade_passageiros  INTEGER      NOT NULL CHECK (quantidade_passageiros > 0),

    -- TIMESTAMP = data + hora (combina com LocalDateTime no Java).
    data_hora_inicio        TIMESTAMP    NOT NULL,
    data_hora_fim           TIMESTAMP    NOT NULL,

    -- Para onde o veículo vai (finalidade do agendamento).
    destino                 VARCHAR(200) NOT NULL,

    -- Status guardado como TEXTO: 'AGENDADO', 'CANCELADO' ou 'CONCLUIDO'.
    status                  VARCHAR(20)  NOT NULL,

    -- Coluna que guarda o id do veículo deste agendamento.
    -- É ela que faz a ligação entre as duas tabelas.
    veiculo_id              BIGINT       NOT NULL,

    -- CHAVE ESTRANGEIRA: veiculo_id precisa existir em veiculos(id).
    -- O banco não deixa criar agendamento para um veículo inexistente.
    CONSTRAINT fk_agendamento_veiculo
        FOREIGN KEY (veiculo_id) REFERENCES veiculos (id),

    -- O início precisa ser antes do fim (segunda barreira, além do Java).
    CONSTRAINT ck_agendamento_periodo
        CHECK (data_hora_inicio < data_hora_fim),

    -- Só aceita os três status válidos.
    CONSTRAINT ck_agendamento_status
        CHECK (status IN ('AGENDADO', 'CANCELADO', 'CONCLUIDO'))
);

-- Índice: deixa mais rápida a busca de agendamentos por veículo
-- (usada no filtro ?veiculoId= e na verificação de conflito).
CREATE INDEX idx_agendamentos_veiculo ON agendamentos (veiculo_id);
