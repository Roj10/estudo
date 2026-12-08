-- =====================================================================
--  MIGRATION V4 - cria a tabela turma e RELACIONA aluno com turma
-- =====================================================================
--  ANTES: aluno tinha uma coluna de texto "classe" ('3A', '3B'...).
--         Problema: "3A", "3 A" e "3a" seriam turmas diferentes, e não
--         dá para guardar mais nada sobre a turma (ano, etc.).
--  DEPOIS: existe a tabela turma, e cada aluno aponta para UMA turma
--          pela coluna turma_id (chave estrangeira).
--
--  RELACIONAMENTO 1:N (um-para-muitos):
--     UMA turma  ---->  MUITOS alunos
--     turma (id)  <---  aluno (turma_id)
--  A chave estrangeira fica SEMPRE do lado do "muitos" (aluno).
--
--  Esta migration também LEVA OS DADOS que já existiam: cada valor
--  diferente de "classe" vira uma turma, e o aluno passa a apontar para ela.
-- =====================================================================

-- 1) Cria a tabela turma
CREATE TABLE turma (
    id         BIGSERIAL    PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,
    ano_letivo INT          NOT NULL,
    CONSTRAINT uk_turma_nome UNIQUE (nome),                         -- não existem duas turmas com o mesmo nome
    CONSTRAINT ck_turma_ano CHECK (ano_letivo BETWEEN 2000 AND 2100)
);

-- 2) Transforma cada "classe" que já existia em uma turma (ano = ano atual)
INSERT INTO turma (nome, ano_letivo)
SELECT DISTINCT classe, CAST(EXTRACT(YEAR FROM CURRENT_DATE) AS INT)
FROM aluno;

-- 3) Cria a coluna da chave estrangeira no aluno (vazia por enquanto)
ALTER TABLE aluno ADD COLUMN turma_id BIGINT;

-- 4) Preenche: cada aluno aponta para a turma com o nome da sua classe antiga
UPDATE aluno SET turma_id = (SELECT t.id FROM turma t WHERE t.nome = aluno.classe);

-- 5) Agora todo aluno tem turma: a coluna vira obrigatória
ALTER TABLE aluno ALTER COLUMN turma_id SET NOT NULL;

-- 6) CHAVE ESTRANGEIRA: o banco só aceita turma_id que exista em turma(id).
--    Também impede apagar uma turma que ainda tem alunos.
ALTER TABLE aluno ADD CONSTRAINT fk_aluno_turma FOREIGN KEY (turma_id) REFERENCES turma (id);

-- 7) A coluna de texto antiga não é mais necessária
ALTER TABLE aluno DROP COLUMN classe;
