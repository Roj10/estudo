-- =====================================================================
--  MIGRATION V3 - cria a tabela de usuários (quem pode fazer login)
-- =====================================================================
--  Cada coluna aqui tem um atributo igual na entidade entity/Usuario.java.
--  Se não baterem, o Hibernate (ddl-auto=validate) acusa erro ao subir.
-- =====================================================================
CREATE TABLE usuario (
    -- BIGSERIAL = BIGINT com contador automático (o banco gera o id)
    id     BIGSERIAL    PRIMARY KEY,
    nome   VARCHAR(100) NOT NULL,
    -- o e-mail é o "login" do usuário
    email  VARCHAR(150) NOT NULL,
    -- aqui fica o HASH BCrypt da senha (ex.: $2a$10$Xk3...), NUNCA a senha pura.
    -- Um hash BCrypt tem 60 caracteres; 100 dá folga.
    senha  VARCHAR(100) NOT NULL,
    -- 'ADMIN' ou 'USER' (o enum entity/Perfil.java salvo como texto)
    perfil VARCHAR(20)  NOT NULL,

    -- não podem existir dois usuários com o mesmo e-mail
    CONSTRAINT uk_usuario_email UNIQUE (email),
    -- o banco só aceita estes dois perfis
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('ADMIN', 'USER'))
);
