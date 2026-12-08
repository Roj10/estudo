# API de Turmas e Alunos

API REST de cadastro de turmas e alunos, construída com **Java 17, Spring Boot, PostgreSQL, Spring Data JPA, Flyway e Spring Security**.

**Modelo de dados:** uma **turma** tem vários **alunos**, e cada aluno pertence a uma turma (relacionamento 1:N, chave estrangeira `aluno.turma_id → turma.id`).

```
turma (id, nome, ano_letivo)  1 ──── N  aluno (id, nome, idade, turma_id)
usuario (id, nome, email, senha[BCrypt], perfil)
```

> Quer construir uma API parecida do zero? Veja o passo a passo em [`ROTEIRO.md`](ROTEIRO.md).

## Como rodar

1. Tenha o PostgreSQL rodando e crie o banco:
   ```sql
   CREATE DATABASE renan;
   ```
2. Copie `application-local.properties.example` para `src/main/resources/application-local.properties` e preencha a senha do Postgres e o e-mail/senha do admin inicial.
   Esse arquivo está no `.gitignore` e **não vai para o GitHub**.
   *(Alternativa: usar variáveis de ambiente `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `ADMIN_EMAIL`, `ADMIN_SENHA`.)*
3. Rode:
   ```bash
   ./mvnw spring-boot:run      # Linux/Mac
   mvnw.cmd spring-boot:run    # Windows
   ```
   O Flyway cria as tabelas sozinho, sem nenhum passo manual. Na primeira execução, o usuário ADMIN configurado é criado automaticamente.

A API sobe em `http://localhost:8080`. A documentação está em [`openapi.yaml`](openapi.yaml), que pode ser aberto no [Swagger Editor](https://editor.swagger.io) ou importado no Postman/Insomnia.

## Estrutura (arquitetura em camadas)

```
src/main/java/com/example/demo
├── controller/   -> recebe a requisição HTTP e devolve a resposta (sem regra de negócio)
├── service/      -> regras de negócio
├── repository/   -> acesso ao banco (Spring Data JPA)
├── entity/       -> classes mapeadas para as tabelas
├── dto/          -> o que entra (Request) e o que sai (Response) da API
├── exception/    -> exceções da aplicação + tratamento global de erros
└── security/     -> configuração de autenticação e autorização
src/main/resources/db/migration -> migrations do Flyway
```

## Regras de negócio

- Não existem duas turmas com o mesmo nome (409).
- Uma turma só pode ser excluída se não tiver alunos (409).
- Um aluno só pode ser cadastrado ou movido para uma turma que existe (404).
- O e-mail do usuário é único (409), e todo cadastro público nasce com perfil `USER`.

## Segurança

- **Autenticação:** HTTP Basic (e-mail + senha), com usuários salvos na tabela `usuario`.
- **Senhas:** armazenadas com hash **BCrypt**, nunca em texto puro.
- **Perfis:** `ADMIN` e `USER`. Só um ADMIN pode promover outro usuário.
- **Respostas:** `401` quando falta login ou ele está errado; `403` quando o perfil não tem permissão. As duas vêm em JSON.

| Operação | Acesso |
|---|---|
| `POST /usuarios/registro` | público |
| todos os `GET` de `/turmas` e `/alunos` | público |
| `POST /alunos`, `PUT /alunos/{id}`, `PATCH /alunos/{id}` | USER ou ADMIN |
| `GET /usuarios/me` | qualquer usuário logado |
| `POST /turmas`, `PUT /turmas/{id}`, `DELETE /turmas/{id}` | ADMIN |
| `DELETE /alunos/{id}` | ADMIN |
| `GET /usuarios`, `PATCH /usuarios/{id}/perfil` | ADMIN |

## Status HTTP usados

| Código | Quando |
|---|---|
| 200 OK | consulta ou atualização com sucesso |
| 201 Created | recurso criado (com header `Location`) |
| 204 No Content | exclusão com sucesso |
| 400 Bad Request | campos inválidos ou JSON mal formatado |
| 401 Unauthorized | sem login ou login inválido |
| 403 Forbidden | perfil sem permissão |
| 404 Not Found | registro inexistente (aluno, turma ou rota) |
| 409 Conflict | regra de negócio violada (nome de turma repetido, turma com alunos, e-mail repetido) |
| 500 Internal Server Error | erro inesperado (sem expor detalhes internos) |

Exemplo de erro padronizado:
```json
{
  "timestamp": "2026-12-08T13:00:00Z",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Um ou mais campos estão inválidos",
  "caminho": "/alunos",
  "campos": { "nome": "O nome é obrigatório" }
}
```

## Migrations

| Versão | O que faz |
|---|---|
| V1 | cria a tabela `aluno` |
| V2 | corrige `aluno`: id gerado pelo banco (identity), remove `UNIQUE` da idade, adiciona `CHECK` de idade |
| V3 | cria a tabela `usuario` (e-mail único, perfil `ADMIN`/`USER`) |
| V4 | cria a tabela `turma`, transforma a antiga coluna `classe` em turmas e liga `aluno.turma_id → turma.id` |

## Testando manualmente no Postman

### Como montar uma requisição

1. Clique em **+** (nova aba) ou **New → HTTP**.
2. **Método**: no menu à esquerda da URL, escolha `GET`, `POST`, `PUT`, `PATCH` ou `DELETE`.
3. **URL**: ex.: `http://localhost:8080/turmas`.
4. **Login** (só se a rota exigir): aba **Authorization → Auth Type = Basic Auth** → **Username** (e-mail) e **Password**. Para rotas públicas, escolha **No Auth**.
5. **Corpo** (só em POST, PUT e PATCH): aba **Body → raw** → no menu à direita troque *Text* por **JSON** → cole o JSON.
6. Clique em **Send** e confira o status no canto direito da resposta.

### Roteiro de testes (na ordem, com o banco recém-criado)

**ADMIN** = e-mail e senha configurados em `app.admin.email` / `app.admin.senha`. **Maria** = `maria@escola.com` / `senha123` (criada no passo 5).
Todas as URLs começam com `http://localhost:8080`.

| # | Método e URL | Login | Body (JSON) | Esperado |
|---|---|---|---|---|
| 1 | `POST /turmas` | ADMIN | `{"nome":"3A","anoLetivo":2026}` | **201** |
| 2 | `POST /turmas` | ADMIN | `{"nome":"3B","anoLetivo":2026}` | **201** |
| 3 | `POST /turmas` | ADMIN | `{"nome":"3a","anoLetivo":2026}` | **409** nome repetido |
| 4 | `GET /turmas` | nenhum | — | **200** |
| 5 | `POST /usuarios/registro` | nenhum | `{"nome":"Maria","email":"maria@escola.com","senha":"senha123"}` | **201** |
| 6 | `POST /alunos` | Maria | `{"nome":"Ana","idade":17,"turmaId":1}` | **201** |
| 7 | `POST /alunos` | Maria | `{"nome":"Bruno","idade":17,"turmaId":1}` | **201** |
| 8 | `POST /alunos` | nenhum | `{"nome":"Caio","idade":15,"turmaId":1}` | **401** sem login |
| 9 | `POST /alunos` | Maria | `{"nome":"Caio","idade":15,"turmaId":999}` | **404** turma não existe |
| 10 | `POST /alunos` | Maria | `{"nome":"","idade":0}` | **400** validação |
| 11 | `GET /alunos` | nenhum | — | **200** |
| 12 | `GET /alunos/999` | nenhum | — | **404** |
| 13 | `PUT /alunos/1` | Maria | `{"nome":"Ana Souza","idade":18,"turmaId":1}` | **200** |
| 14 | `PATCH /alunos/1` | Maria | `{"turmaId":2}` | **200**, `turmaNome` = "3B" |
| 15 | `GET /turmas/1/alunos` | nenhum | — | **200**, só o Bruno |
| 16 | `DELETE /alunos/2` | Maria | — | **403**, só ADMIN exclui |
| 17 | `DELETE /turmas/1` | ADMIN | — | **409**, a turma ainda tem o Bruno |
| 18 | `DELETE /alunos/2` | ADMIN | — | **204** |
| 19 | `DELETE /turmas/1` | ADMIN | — | **204**, agora está vazia |
| 20 | `GET /usuarios/me` | Maria | — | **200**, perfil USER |

### Cuidados

- **Confira a aba Authorization ao trocar de requisição.** Se ficou o login de outra, o resultado muda (ex.: um 401 vira 201).
- **Esqueceu de escolher JSON no Body?** A API responde **415**.
- Para não reescrever tudo, **duplique** a aba: botão direito → **Duplicate Tab**.
- Também existe uma coleção pronta com 29 requisições: importe `postman_collection.json` (**Import**) e ajuste a variável `adminSenha` na aba **Variables** da coleção.

## Adaptando para outro tema: renomear no IntelliJ

### 1. Renomear classes, atributos e métodos (Shift+F6)

1. Clique no nome da classe (ex.: `Turma` em `public class Turma`) ou no arquivo, na árvore da esquerda.
2. Aperte **Shift+F6** (ou botão direito → **Refactor → Rename…**).
3. Digite o novo nome (ex.: `Categoria`) e aperte **Enter**.
4. Se abrir uma janela perguntando se quer renomear também variáveis, testes e classes parecidas (`TurmaService`, `TurmaRepository`…), **marque tudo** e clique **OK**.

Ele troca o nome do arquivo, todos os `import`, todos os usos e os getters e setters, quando você renomeia um atributo.
Faça em cada classe e atributo do tema: `Turma`, `TurmaService`, `TurmaController`, `TurmaRequestDTO`, os atributos `turma` e `turmaId` em `Aluno` e nos DTOs…

### 2. O que o Rename NÃO troca (trocar à mão)

O Rename não mexe em textos entre aspas nem em arquivos que não são Java:

| Onde | Exemplo | Por que importa |
|---|---|---|
| Rotas | `@RequestMapping("/turmas")` | A URL continua a antiga |
| Tabela e coluna | `@Table(name = "turma")`, `@JoinColumn(name = "turma_id")` | Tem que bater com a migration |
| **Métodos de consulta pelo nome** | `findByTurmaId`, `existsByTurmaId` | **A aplicação nem sobe** se o nome não bater com o atributo |
| Mensagens | `"Turma com id ... não encontrada"` | Só estética |
| `SecurityConfig` | `"/turmas/**"` | As regras de acesso param de funcionar |
| Migrations `.sql`, `openapi.yaml`, README | `CREATE TABLE turma` | O banco fica com o nome antigo |

### 3. Pegar o que sobrou (Ctrl+Shift+R)

1. **Ctrl+Shift+R** (Replace in Files).
2. Em cima, `Turma`; embaixo, `Categoria`.
3. Ative **Match case** (o botão **Cc**).
4. Revise a lista e clique em **Replace All**.
5. Repita para `turma` → `categoria` e `turmas` → `categorias`.

Para só **procurar** (conferência final), use **Ctrl+Shift+F** e busque `turma`.

### 4. Depois de trocar

1. Mudou as migrations? **Recrie o banco** (`DROP DATABASE renan;` e `CREATE DATABASE renan;`), porque o Flyway reclama se uma migration que já rodou foi alterada.
2. **Build → Rebuild Project** e rode. Se aparecer `No property 'turma' found`, sobrou algum `findByTurma...` num repository.

> Na prova, renomear tudo pode levar mais tempo do que parece. Muitas vezes é mais rápido **copiar só o que não muda** (`exception/`, `security/`) e escrever as classes do tema seguindo o [`ROTEIRO.md`](ROTEIRO.md).

## Testando rápido (curl)

Considere que o admin configurado é `admin@escola.com` com a senha `SENHA_ADMIN`.

```bash
# criar turma (só ADMIN)
curl -u admin@escola.com:SENHA_ADMIN -X POST http://localhost:8080/turmas \
  -H "Content-Type: application/json" -d '{"nome":"3A","anoLetivo":2026}'

# criar conta (público)
curl -X POST http://localhost:8080/usuarios/registro -H "Content-Type: application/json" \
  -d '{"nome":"Maria","email":"maria@escola.com","senha":"senha123"}'

# cadastrar aluno na turma 1 (logado)
curl -u maria@escola.com:senha123 -X POST http://localhost:8080/alunos \
  -H "Content-Type: application/json" -d '{"nome":"Ana","idade":17,"turmaId":1}'

# alunos da turma 1 (público)
curl http://localhost:8080/turmas/1/alunos

# excluir turma com alunos (ADMIN) -> 409
curl -u admin@escola.com:SENHA_ADMIN -X DELETE http://localhost:8080/turmas/1

# excluir aluno com a Maria (USER) -> 403
curl -u maria@escola.com:senha123 -X DELETE http://localhost:8080/alunos/1
```

## Testes

```bash
./mvnw test
```
`AlunoServiceTest` e `TurmaServiceTest` testam as regras dos services com Mockito, sem precisar de banco.
