# Guia da Prova: API REST com Spring Boot (qualquer tema)

Guia completo para construir uma API do zero: Java + Spring Boot + PostgreSQL + JPA + Flyway + Security.
Todo código usa um tema genérico: **Pai** (o "um") e **Filho** (o "muitos"). Troque pelos nomes do seu tema:

| Tema | Pai (1) | Filho (N) |
|---|---|---|
| Escola | Turma | Aluno |
| Loja | Categoria | Produto |
| Biblioteca | Autor | Livro |
| Clínica | Medico | Consulta |
| Oficina | Cliente | Veiculo |

---

## Sumário

1. [Plano de 2h30](#1-plano-de-2h30)
2. [O caminho de uma requisição](#2-o-caminho-de-uma-requisição)
3. [Fase 0: planejar no papel](#3-fase-0-planejar-no-papel)
4. [Fase 1: configuração](#4-fase-1-configuração)
5. [Fase 2: migrations](#5-fase-2-migrations)
6. [Fase 3: entidades](#6-fase-3-entidades)
7. [Fase 4: repositories](#7-fase-4-repositories)
8. [Fase 5: DTOs](#8-fase-5-dtos)
9. [Fase 6: exceções e tratamento de erros](#9-fase-6-exceções-e-tratamento-de-erros)
10. [Fase 7: services](#10-fase-7-services)
11. [Fase 8: controllers](#11-fase-8-controllers)
12. [Fase 9: segurança](#12-fase-9-segurança)
13. [Fase 10: acabamento (PATCH, openapi, README)](#13-fase-10-acabamento)
14. [Fase 11: conferência final e GitHub](#14-fase-11-conferência-final-e-github)
15. [Testar no Postman](#15-testar-no-postman)
16. [Erros comuns e como resolver](#16-erros-comuns-e-como-resolver)
17. [Renomear no IntelliJ](#17-renomear-no-intellij)
18. [Colas rápidas (anotações e status)](#18-colas-rápidas)
19. [Perguntas da apresentação](#19-perguntas-da-apresentação)

---

## 1. Plano de 2h30

**Estratégia: fatia vertical.** Termine **uma entidade inteira funcionando** (do banco ao Postman) antes de começar a próxima. A qualquer momento existe uma versão que roda.

| Horário | O que fazer | Marco funcionando |
|---|---|---|
| 0:00 – 0:10 | Planejar (5 min) + configuração + segurança provisória | App sobe vazia |
| 0:10 – 0:55 | **Só o Pai**: migration, entidade, repository, DTOs, exceptions, service, controller | **MARCO 1:** CRUD do Pai com validação e erros |
| 0:55 – 1:30 | **Filho** com relacionamento + regra "não excluir Pai com Filhos" | **MARCO 2:** duas entidades relacionadas |
| 1:30 – 2:10 | **Segurança**: usuário, BCrypt, perfis, 401/403 | **MARCO 3:** API protegida |
| 2:10 – 2:20 | openapi.yaml, README (PATCH se der tempo) | **MARCO 4:** completo |
| 2:20 – 2:30 | **Reserva**: recriar banco do zero, testar, `git push` | Entregue |

### Salvar no Git a cada marco

No terminal do IntelliJ (aba **Terminal**), uma vez só:
```bash
git init
```
A cada marco que funcionou:
```bash
git add .
git commit -m "Marco 1 - CRUD do Pai funcionando"
```
Quebrou e não acha o erro? Volte ao último marco:
```bash
git checkout .     # desfaz alterações nos arquivos existentes
git clean -nd      # MOSTRA os arquivos novos que seriam apagados
git clean -fd      # apaga esses arquivos novos
```

### Regras de ouro

1. **Estourou o tempo de uma fase? Volte ao último marco e siga.** Fase pela metade que não roda vale menos que nada.
2. **Rode a aplicação a cada arquivo novo.** Erro achado cedo leva 1 minuto para resolver.
3. **Não fique mais de 10 min num erro.** Leia a linha `Caused by:`; se não resolver, comente o trecho e siga.
4. **Os últimos 10 min são para testar e fazer o push.** O que não chega no GitHub vale zero.
5. **API que roda com menos coisas vale mais do que API completa que não sobe.**

---

## 2. O caminho de uma requisição

```
Postman (JSON)
   │
   ▼
SecurityConfig ........ "porteiro": tem login? tem permissão?   (401 / 403)
   │
   ▼
Controller ............ recebe HTTP, @Valid valida o DTO         (400)
   │                    devolve status: 200 / 201 / 204
   ▼
Service ............... REGRAS DE NEGÓCIO, converte DTO <-> Entidade
   │                    lança exceção se algo der errado         (404 / 409)
   ▼
Repository ............ fala com o banco (Spring Data JPA)
   │
   ▼
PostgreSQL (tabelas criadas pelas migrations do Flyway)

Erro em qualquer camada -> sobe até o GlobalExceptionHandler -> JSON de erro padrão
```

| Camada | Pasta | Faz | NUNCA faz |
|---|---|---|---|
| Controller | `controller/` | HTTP: recebe, chama o service, devolve o status | Regra de negócio, acessar o banco |
| Service | `service/` | Regras, conversão DTO/entidade, lança exceções | Saber de HTTP (status, URL) |
| Repository | `repository/` | Consultas ao banco | Regra de negócio |
| Entity | `entity/` | Espelho da tabela | Sair da API (vai sempre DTO) |
| DTO | `dto/` | Formato do que entra (com validação) e do que sai | Ser salvo no banco |

### Onde fica o CRUD

O CRUD não fica num arquivo só: cada operação passa pelas três camadas.

| Operação | Rota | Controller | Service | Repository (já vem pronto) |
|---|---|---|---|---|
| **C**reate | `POST /filhos` | `salvar` | `salvar` | `save` → INSERT |
| **R**ead (todos) | `GET /filhos` | `listar` | `listar` | `findAll` → SELECT |
| **R**ead (um) | `GET /filhos/{id}` | `buscarPorId` | `buscarPorId` | `findById` → SELECT … WHERE id |
| **U**pdate (tudo) | `PUT /filhos/{id}` | `atualizar` | `atualizar` | `save` → UPDATE |
| **U**pdate (parte) | `PATCH /filhos/{id}` | `atualizarParcial` | `atualizarParcial` | `save` → UPDATE |
| **D**elete | `DELETE /filhos/{id}` | `excluir` | `excluir` | `delete` → DELETE |

O Pai segue o mesmo padrão, em `/pais`, e ainda tem a rota `GET /pais/{id}/filhos`.

---

## 3. Fase 0: planejar no papel

Antes de abrir a IDE (no máximo 5 min), anote:

1. **Entidades e campos**, com tipo: texto (`String`), número inteiro (`Integer`), dinheiro (`BigDecimal`), data (`LocalDate`), sim/não (`Boolean`).
2. **Relacionamento**: quem é o "um" (Pai) e quem é o "muitos" (Filho)? A **chave estrangeira fica no Filho**.
3. **Validações**: obrigatórios, tamanhos, mínimos e máximos.
4. **Regras de negócio** (precisa de pelo menos uma ou duas):
   - nome único → 409;
   - não excluir Pai que tem Filhos → 409;
   - Filho só com Pai existente → 404;
   - estoque/quantidade não pode ficar negativo → 409 ou 400;
   - data de fim não pode ser antes da de início → 400.
5. **Perfis**: o que é público, o que precisa de login (USER) e o que é só ADMIN.

---

## 4. Fase 1: configuração

### `src/main/resources/application.properties`
```properties
spring.application.name=demo

# Lê também o arquivo local com senhas (que NÃO vai para o GitHub)
spring.config.import=optional:classpath:application-local.properties,optional:file:./application-local.properties

spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/renan}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:}

# Flyway cria as tabelas; o Hibernate só confere se as entidades batem
spring.flyway.enabled=true
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false

# Admin criado ao iniciar (valores reais no arquivo local)
app.admin.email=${ADMIN_EMAIL:}
app.admin.senha=${ADMIN_SENHA:}
```

### `src/main/resources/application-local.properties` (NÃO vai para o GitHub)
```properties
spring.datasource.password=SUA_SENHA_DO_POSTGRES
app.admin.email=admin@escola.com
app.admin.senha=admin123
```

### `.gitignore` (na raiz)
```
target/
application-local.properties
.idea/
*.iml
```

### Criar o banco
pgAdmin → **Servers** → seu servidor → botão direito em **Databases** → **Create → Database** → nome `renan` → **Save**.
(Para conectar o servidor no pgAdmin: Host `localhost`, Port `5432`, Username `postgres`, senha da instalação.)

### Segurança PROVISÓRIA: `security/SecurityConfig.java`
Sem isto, o Spring Security bloqueia tudo e não dá para testar. Na Fase 9 ela é trocada pela versão definitiva.
```java
package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
```

**CHECKPOINT:** rode a aplicação. Tem que aparecer `Started DemoApplication`.

---

## 5. Fase 2: migrations

Pasta: `src/main/resources/db/migration/`
Nome: **`V` maiúsculo + número + DOIS underlines + descrição + `.sql`**, ex.: `V1__criacao_tabela_pai.sql`.

### `V1__criacao_tabela_pai.sql`
```sql
CREATE TABLE pai (
    id   BIGSERIAL    PRIMARY KEY,         -- BIGSERIAL: o banco gera o id
    nome VARCHAR(100) NOT NULL,
    CONSTRAINT uk_pai_nome UNIQUE (nome)
);
```

### `V2__criacao_tabela_filho.sql`
```sql
CREATE TABLE filho (
    id     BIGSERIAL    PRIMARY KEY,
    nome   VARCHAR(100) NOT NULL,
    pai_id BIGINT       NOT NULL,
    CONSTRAINT fk_filho_pai FOREIGN KEY (pai_id) REFERENCES pai (id)
);
```

### `V3__criacao_tabela_usuario.sql` (Fase 9)
```sql
CREATE TABLE usuario (
    id     BIGSERIAL    PRIMARY KEY,
    nome   VARCHAR(100) NOT NULL,
    email  VARCHAR(150) NOT NULL,
    senha  VARCHAR(100) NOT NULL,          -- hash BCrypt (60 caracteres)
    perfil VARCHAR(20)  NOT NULL,
    CONSTRAINT uk_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('ADMIN', 'USER'))
);
```

Tipos SQL ↔ Java:

| SQL | Java |
|---|---|
| `BIGSERIAL` / `BIGINT` | `Long` |
| `INT` | `Integer` |
| `VARCHAR(n)` | `String` |
| `NUMERIC(10,2)` | `BigDecimal` |
| `DATE` | `LocalDate` |
| `TIMESTAMP` | `LocalDateTime` |
| `BOOLEAN` | `Boolean` |

**Regras:**
- A tabela do Pai vem **antes** da do Filho.
- Migration que já rodou **não se edita**: crie uma nova (V4…). Ainda treinando? Recrie o banco.
- O nome da coluna no SQL fica em snake_case: o atributo `anoLetivo` vira a coluna `ano_letivo`.

**CHECKPOINT:** rode e veja as tabelas no pgAdmin (**Tables** → botão direito → **Refresh**).

---

## 6. Fase 3: entidades

### `entity/Pai.java`
```java
package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "pai")
public class Pai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // o banco gera o id
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    // Getters e setters: Alt+Insert -> Getter and Setter -> selecionar todos
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}
```

### `entity/Filho.java`
```java
package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "filho")
public class Filho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    // RELACIONAMENTO: MUITOS filhos para UM pai.
    // No Java fica o OBJETO Pai; no banco, só o número (pai_id).
    @ManyToOne(optional = false)
    @JoinColumn(name = "pai_id", nullable = false)
    private Pai pai;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Pai getPai() { return pai; }
    public void setPai(Pai pai) { this.pai = pai; }
}
```

**CHECKPOINT:** rode. Se aparecer `Schema-validation: missing column`, a entidade e a migration não batem.

---

## 7. Fase 4: repositories

### `repository/PaiRepository.java`
```java
package com.example.demo.repository;

import com.example.demo.entity.Pai;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaiRepository extends JpaRepository<Pai, Long> {
    boolean existsByNomeIgnoreCase(String nome);                 // nome já existe?
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id); // outro com esse nome?
}
```

### `repository/FilhoRepository.java`
```java
package com.example.demo.repository;

import com.example.demo.entity.Filho;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FilhoRepository extends JpaRepository<Filho, Long> {
    List<Filho> findByPaiId(Long paiId);     // WHERE pai_id = ?
    boolean existsByPaiId(Long paiId);        // o pai tem filhos?
}
```

Os métodos que já vêm prontos são `save`, `findAll`, `findById`, `delete`, `existsById` e `count`.
O **nome do método vira a consulta**: `findBy` + Atributo (+ `And`, `Or`, `IgnoreCase`, `Containing`, `GreaterThan`…). O atributo tem que existir na entidade com esse nome exato.

---

## 8. Fase 5: DTOs

### `dto/PaiRequestDTO.java` (entrada: POST e PUT)
```java
package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PaiRequestDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}
```

### `dto/PaiResponseDTO.java` (saída)
```java
package com.example.demo.dto;

import com.example.demo.entity.Pai;

public class PaiResponseDTO {

    private Long id;
    private String nome;

    public PaiResponseDTO(Long id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public static PaiResponseDTO de(Pai pai) {           // entidade -> DTO
        return new PaiResponseDTO(pai.getId(), pai.getNome());
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
}
```

### `dto/FilhoRequestDTO.java`
```java
package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class FilhoRequestDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    @NotNull(message = "O pai é obrigatório (informe paiId)")
    private Long paiId;                     // só o NÚMERO do pai

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Long getPaiId() { return paiId; }
    public void setPaiId(Long paiId) { this.paiId = paiId; }
}
```

### `dto/FilhoResponseDTO.java`
```java
package com.example.demo.dto;

import com.example.demo.entity.Filho;

public class FilhoResponseDTO {

    private Long id;
    private String nome;
    private Long paiId;
    private String paiNome;

    public FilhoResponseDTO(Long id, String nome, Long paiId, String paiNome) {
        this.id = id;
        this.nome = nome;
        this.paiId = paiId;
        this.paiNome = paiNome;
    }

    public static FilhoResponseDTO de(Filho f) {
        return new FilhoResponseDTO(f.getId(), f.getNome(),
                f.getPai().getId(), f.getPai().getNome());
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public Long getPaiId() { return paiId; }
    public String getPaiNome() { return paiNome; }
}
```

### `dto/FilhoPatchDTO.java` (PATCH: tudo opcional)
```java
package com.example.demo.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class FilhoPatchDTO {

    @Pattern(regexp = ".*\\S.*", message = "O nome não pode ser vazio")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;      // null = não alterar

    private Long paiId;       // null = não alterar

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Long getPaiId() { return paiId; }
    public void setPaiId(Long paiId) { this.paiId = paiId; }
}
```

**Por que usar DTO?** O cliente não manda o `id` (quem gera é o banco). A validação fica separada da entidade. E nunca se devolve um dado sensível, como a senha.

---

## 9. Fase 6: exceções e tratamento de erros

Estas 4 classes são **iguais em qualquer tema**. Vale decorar.

### `exception/RecursoNaoEncontradoException.java`
```java
package com.example.demo.exception;

public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
```

### `exception/RegraNegocioException.java`
```java
package com.example.demo.exception;

public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
```

### `exception/ErroResponse.java`
```java
package com.example.demo.exception;

import java.time.Instant;
import java.util.Map;

public record ErroResponse(String timestamp, int status, String erro,
                           String mensagem, String caminho, Map<String, String> campos) {

    public static ErroResponse of(int status, String erro, String mensagem, String caminho) {
        return new ErroResponse(Instant.now().toString(), status, erro, mensagem, caminho, null);
    }

    public static ErroResponse of(int status, String erro, String mensagem, String caminho,
                                  Map<String, String> campos) {
        return new ErroResponse(Instant.now().toString(), status, erro, mensagem, caminho, campos);
    }
}
```

### `exception/GlobalExceptionHandler.java`
```java
package com.example.demo.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)                         // 404
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    @ExceptionHandler(RegraNegocioException.class)                                 // 409
    public ResponseEntity<ErroResponse> regraNegocio(RegraNegocioException ex, HttpServletRequest req) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage(), req);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)                       // 400 (@Valid)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError e : ex.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(e.getField(), e.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(ErroResponse.of(400, "Bad Request",
                "Um ou mais campos estão inválidos", req.getRequestURI(), campos));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)                       // 400 JSON quebrado
    public ResponseEntity<ErroResponse> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return resposta(HttpStatus.BAD_REQUEST, "Corpo da requisição ausente ou mal formatado", req);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)                   // 400 /pais/abc
    public ResponseEntity<ErroResponse> tipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return resposta(HttpStatus.BAD_REQUEST, "Valor inválido para o parâmetro '" + ex.getName() + "'", req);
    }

    @ExceptionHandler(NoResourceFoundException.class)                              // 404 rota inexistente
    public ResponseEntity<ErroResponse> rotaInexistente(NoResourceFoundException ex, HttpServletRequest req) {
        return resposta(HttpStatus.NOT_FOUND, "Recurso não encontrado", req);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)                // 405
    public ResponseEntity<ErroResponse> metodo(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return resposta(HttpStatus.METHOD_NOT_ALLOWED, "Método " + ex.getMethod() + " não suportado nesta rota", req);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)                    // 415 sem JSON
    public ResponseEntity<ErroResponse> formato(HttpMediaTypeNotSupportedException ex, HttpServletRequest req) {
        return resposta(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Envie o corpo em JSON (Content-Type: application/json)", req);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)                       // 409 restrição do banco
    public ResponseEntity<ErroResponse> integridade(DataIntegrityViolationException ex, HttpServletRequest req) {
        return resposta(HttpStatus.CONFLICT, "Operação viola uma restrição do banco de dados", req);
    }

    @ExceptionHandler(Exception.class)                                             // 500 qualquer outro
    public ResponseEntity<ErroResponse> generico(Exception ex, HttpServletRequest req) {
        log.error("Erro inesperado em {}", req.getRequestURI(), ex);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno no servidor", req);
    }

    private ResponseEntity<ErroResponse> resposta(HttpStatus status, String mensagem, HttpServletRequest req) {
        return ResponseEntity.status(status)
                .body(ErroResponse.of(status.value(), status.getReasonPhrase(), mensagem, req.getRequestURI()));
    }
}
```

---

## 10. Fase 7: services

### `service/PaiService.java`
```java
package com.example.demo.service;

import com.example.demo.dto.FilhoResponseDTO;
import com.example.demo.dto.PaiRequestDTO;
import com.example.demo.dto.PaiResponseDTO;
import com.example.demo.entity.Pai;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.exception.RegraNegocioException;
import com.example.demo.repository.FilhoRepository;
import com.example.demo.repository.PaiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaiService {

    private final PaiRepository repository;
    private final FilhoRepository filhoRepository;   // adicione na fase do Filho

    public PaiService(PaiRepository repository, FilhoRepository filhoRepository) {
        this.repository = repository;
        this.filhoRepository = filhoRepository;
    }

    @Transactional
    public PaiResponseDTO salvar(PaiRequestDTO dto) {
        String nome = dto.getNome().trim();
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioException("Já existe um registro com o nome " + nome);   // 409
        }
        Pai pai = new Pai();
        pai.setNome(nome);
        return PaiResponseDTO.de(repository.save(pai));
    }

    @Transactional(readOnly = true)
    public List<PaiResponseDTO> listar() {
        return repository.findAll().stream().map(PaiResponseDTO::de).toList();
    }

    @Transactional(readOnly = true)
    public PaiResponseDTO buscarPorId(Long id) {
        return PaiResponseDTO.de(buscarEntidade(id));
    }

    @Transactional
    public PaiResponseDTO atualizar(Long id, PaiRequestDTO dto) {
        Pai pai = buscarEntidade(id);
        String nome = dto.getNome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new RegraNegocioException("Já existe um registro com o nome " + nome);
        }
        pai.setNome(nome);
        return PaiResponseDTO.de(repository.save(pai));
    }

    @Transactional
    public void excluir(Long id) {
        Pai pai = buscarEntidade(id);
        if (filhoRepository.existsByPaiId(id)) {
            throw new RegraNegocioException("Não é possível excluir: ainda existem registros vinculados"); // 409
        }
        repository.delete(pai);
    }

    @Transactional(readOnly = true)
    public List<FilhoResponseDTO> listarFilhos(Long id) {           // GET /pais/{id}/filhos
        buscarEntidade(id);                                          // 404 se não existir
        return filhoRepository.findByPaiId(id).stream().map(FilhoResponseDTO::de).toList();
    }

    // Público: o FilhoService usa
    public Pai buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Registro com id " + id + " não encontrado"));
    }
}
```

> **No Marco 1** (só o Pai), deixe de fora o `FilhoRepository`, o `excluir` com checagem e o `listarFilhos`. Adicione esses trechos quando criar o Filho.

### `service/FilhoService.java`
```java
package com.example.demo.service;

import com.example.demo.dto.FilhoPatchDTO;
import com.example.demo.dto.FilhoRequestDTO;
import com.example.demo.dto.FilhoResponseDTO;
import com.example.demo.entity.Filho;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.repository.FilhoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FilhoService {

    private final FilhoRepository repository;
    private final PaiService paiService;

    public FilhoService(FilhoRepository repository, PaiService paiService) {
        this.repository = repository;
        this.paiService = paiService;
    }

    @Transactional
    public FilhoResponseDTO salvar(FilhoRequestDTO dto) {
        Filho filho = new Filho();
        preencher(filho, dto);
        return FilhoResponseDTO.de(repository.save(filho));
    }

    @Transactional(readOnly = true)
    public List<FilhoResponseDTO> listar() {
        return repository.findAll().stream().map(FilhoResponseDTO::de).toList();
    }

    @Transactional(readOnly = true)
    public FilhoResponseDTO buscarPorId(Long id) {
        return FilhoResponseDTO.de(buscarEntidade(id));
    }

    @Transactional
    public FilhoResponseDTO atualizar(Long id, FilhoRequestDTO dto) {
        Filho filho = buscarEntidade(id);
        preencher(filho, dto);
        return FilhoResponseDTO.de(repository.save(filho));
    }

    @Transactional
    public FilhoResponseDTO atualizarParcial(Long id, FilhoPatchDTO dto) {   // PATCH
        Filho filho = buscarEntidade(id);
        if (dto.getNome() != null) {
            filho.setNome(dto.getNome().trim());
        }
        if (dto.getPaiId() != null) {
            filho.setPai(paiService.buscarEntidade(dto.getPaiId()));
        }
        return FilhoResponseDTO.de(repository.save(filho));
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarEntidade(id));
    }

    private Filho buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Registro com id " + id + " não encontrado"));
    }

    private void preencher(Filho filho, FilhoRequestDTO dto) {
        filho.setNome(dto.getNome().trim());
        filho.setPai(paiService.buscarEntidade(dto.getPaiId()));   // número -> objeto (404 se não existir)
    }
}
```

---

## 11. Fase 8: controllers

### `controller/PaiController.java`
```java
package com.example.demo.controller;

import com.example.demo.dto.FilhoResponseDTO;
import com.example.demo.dto.PaiRequestDTO;
import com.example.demo.dto.PaiResponseDTO;
import com.example.demo.service.PaiService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/pais")
public class PaiController {

    private final PaiService service;

    public PaiController(PaiService service) {
        this.service = service;
    }

    @PostMapping                                                       // 201
    public ResponseEntity<PaiResponseDTO> salvar(@Valid @RequestBody PaiRequestDTO dto) {
        PaiResponseDTO criado = service.salvar(dto);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.getId()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @GetMapping                                                        // 200
    public ResponseEntity<List<PaiResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")                                               // 200 / 404
    public ResponseEntity<PaiResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/{id}/filhos")                                        // 200 / 404
    public ResponseEntity<List<FilhoResponseDTO>> listarFilhos(@PathVariable Long id) {
        return ResponseEntity.ok(service.listarFilhos(id));
    }

    @PutMapping("/{id}")                                               // 200 / 400 / 404 / 409
    public ResponseEntity<PaiResponseDTO> atualizar(@PathVariable Long id,
                                                    @Valid @RequestBody PaiRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")                                            // 204 / 404 / 409
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
```

### `controller/FilhoController.java`
Igual ao do Pai, com `@RequestMapping("/filhos")`, sem o `listarFilhos` e com o PATCH:
```java
    @PatchMapping("/{id}")                                             // 200 / 400 / 404
    public ResponseEntity<FilhoResponseDTO> atualizarParcial(@PathVariable Long id,
                                                             @Valid @RequestBody FilhoPatchDTO dto) {
        return ResponseEntity.ok(service.atualizarParcial(id, dto));
    }
```

**De onde vem cada dado:**
- `@RequestBody`: corpo JSON → DTO;
- `@PathVariable`: pedaço da URL (`/pais/5` → `id = 5`);
- `@Valid`: valida o DTO antes de o método rodar (se falhar, 400).

**CHECKPOINT (MARCO 1/2):** teste tudo no Postman ainda sem login. Depois faça `git commit`.

---

## 12. Fase 9: segurança

### `entity/Perfil.java`
```java
package com.example.demo.entity;

public enum Perfil { ADMIN, USER }
```

### `entity/Usuario.java`
```java
package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String senha;                  // hash BCrypt

    @Enumerated(EnumType.STRING)           // salva "ADMIN"/"USER" como texto
    @Column(nullable = false, length = 20)
    private Perfil perfil;

    // getters e setters de todos (Alt+Insert)
}
```

### `repository/UsuarioRepository.java`
```java
package com.example.demo.repository;

import com.example.demo.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
}
```

### `dto/UsuarioRequestDTO.java` e `dto/UsuarioResponseDTO.java`
```java
// UsuarioRequestDTO: SEM campo perfil (ninguém se cadastra como ADMIN)
@NotBlank(message = "O nome é obrigatório")       private String nome;
@NotBlank @Email(message = "E-mail inválido")     private String email;
@NotBlank @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres") private String senha;
// + getters e setters

// UsuarioResponseDTO: SEM a senha
private Long id; private String nome; private String email; private Perfil perfil;
// construtor + static de(Usuario u) + getters
```

### `service/UsuarioService.java`
```java
package com.example.demo.service;

import com.example.demo.dto.UsuarioRequestDTO;
import com.example.demo.dto.UsuarioResponseDTO;
import com.example.demo.entity.Perfil;
import com.example.demo.entity.Usuario;
import com.example.demo.exception.RegraNegocioException;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponseDTO registrar(UsuarioRequestDTO dto) {
        return UsuarioResponseDTO.de(criar(dto.getNome(), dto.getEmail(), dto.getSenha(), Perfil.USER));
    }

    @Transactional
    public Usuario criar(String nome, String email, String senha, Perfil perfil) {
        String e = email.trim().toLowerCase();
        if (repository.existsByEmail(e)) {
            throw new RegraNegocioException("Já existe um usuário com o e-mail " + e);   // 409
        }
        Usuario u = new Usuario();
        u.setNome(nome.trim());
        u.setEmail(e);
        u.setSenha(passwordEncoder.encode(senha));    // NUNCA salvar a senha pura
        u.setPerfil(perfil);
        return repository.save(u);
    }
}
```

### `controller/UsuarioController.java`
```java
package com.example.demo.controller;

import com.example.demo.dto.UsuarioRequestDTO;
import com.example.demo.dto.UsuarioResponseDTO;
import com.example.demo.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) { this.service = service; }

    @PostMapping("/registro")                                            // público, 201
    public ResponseEntity<UsuarioResponseDTO> registrar(@Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(dto));
    }
}
```

### `security/UsuarioDetailsService.java`
```java
package com.example.demo.security;

import com.example.demo.entity.Usuario;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository repository;

    public UsuarioDetailsService(UsuarioRepository repository) { this.repository = repository; }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario u = repository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
        return User.withUsername(u.getEmail())
                .password(u.getSenha())               // hash do banco
                .roles(u.getPerfil().name())          // ADMIN -> ROLE_ADMIN
                .build();
    }
}
```

### `security/ErroSegurancaHandler.java` (401 e 403 em JSON)
```java
package com.example.demo.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Component
public class ErroSegurancaHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override   // 401: sem login ou senha errada
    public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException ex) throws IOException {
        res.setHeader("WWW-Authenticate", "Basic realm=\"api\"");
        escrever(res, 401, "Unauthorized", "Autenticação necessária: credenciais ausentes ou inválidas", req.getRequestURI());
    }

    @Override   // 403: logado, mas sem permissão
    public void handle(HttpServletRequest req, HttpServletResponse res, AccessDeniedException ex) throws IOException {
        escrever(res, 403, "Forbidden", "Seu perfil não tem permissão para esta operação", req.getRequestURI());
    }

    private void escrever(HttpServletResponse res, int status, String erro, String msg, String caminho) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("{\"timestamp\":\"" + Instant.now() + "\",\"status\":" + status
                + ",\"erro\":\"" + erro + "\",\"mensagem\":\"" + msg + "\",\"caminho\":\""
                + caminho.replace("\"", "") + "\",\"campos\":null}");
    }
}
```

### `security/SecurityConfig.java` (DEFINITIVO: substitui o provisório)
```java
package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final ErroSegurancaHandler handler;

    public SecurityConfig(ErroSegurancaHandler handler) { this.handler = handler; }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // PÚBLICO
                .requestMatchers(HttpMethod.POST, "/usuarios/registro").permitAll()
                .requestMatchers(HttpMethod.GET, "/pais", "/pais/**", "/filhos", "/filhos/*").permitAll()
                .requestMatchers("/error").permitAll()
                // SÓ ADMIN
                .requestMatchers(HttpMethod.DELETE, "/filhos/*").hasRole("ADMIN")
                .requestMatchers("/pais", "/pais/**").hasRole("ADMIN")
                // USER ou ADMIN
                .requestMatchers("/filhos", "/filhos/**").hasAnyRole("USER", "ADMIN")
                // resto: precisa de login
                .anyRequest().authenticated())
            .httpBasic(b -> b.authenticationEntryPoint(handler))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(handler).accessDeniedHandler(handler));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```
**A ordem importa:** vale a **primeira** regra que combinar. As específicas vêm antes das gerais.

### `security/AdminInicial.java` (cria o primeiro ADMIN)
```java
package com.example.demo.security;

import com.example.demo.entity.Perfil;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminInicial implements CommandLineRunner {

    private final UsuarioRepository repository;
    private final UsuarioService usuarioService;
    private final String email;
    private final String senha;

    public AdminInicial(UsuarioRepository repository, UsuarioService usuarioService,
                        @Value("${app.admin.email:}") String email,
                        @Value("${app.admin.senha:}") String senha) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || senha.isBlank()) return;
        if (repository.existsByEmail(email.trim().toLowerCase())) return;
        usuarioService.criar("Administrador", email, senha, Perfil.ADMIN);
    }
}
```

**CHECKPOINT (MARCO 3):**
- rota protegida sem login → 401;
- USER em rota de ADMIN → 403;
- ADMIN → funciona.

Depois, `git commit`.

---

## 13. Fase 10: acabamento

1. **PATCH** (se fizer sentido no tema): DTO com campos opcionais; no service, um `if (campo != null)` para cada campo.
2. **`openapi.yaml`** na raiz. Estrutura mínima (repita para cada rota):
```yaml
openapi: 3.0.3
info:
  title: API do Tema
  version: 1.0.0
servers:
  - url: http://localhost:8080
components:
  securitySchemes:
    basicAuth:
      type: http
      scheme: basic
  schemas:
    PaiRequest:
      type: object
      required: [nome]
      properties:
        nome: { type: string, maxLength: 100, example: Exemplo }
    PaiResponse:
      type: object
      properties:
        id: { type: integer, format: int64, example: 1 }
        nome: { type: string, example: Exemplo }
    Erro:
      type: object
      properties:
        timestamp: { type: string }
        status: { type: integer }
        erro: { type: string }
        mensagem: { type: string }
        caminho: { type: string }
paths:
  /pais:
    get:
      summary: Lista todos
      security: []
      responses:
        '200':
          description: OK
          content:
            application/json:
              schema: { type: array, items: { $ref: '#/components/schemas/PaiResponse' } }
    post:
      summary: Cadastra
      security: [ { basicAuth: [] } ]
      requestBody:
        required: true
        content:
          application/json:
            schema: { $ref: '#/components/schemas/PaiRequest' }
      responses:
        '201': { description: Criado, content: { application/json: { schema: { $ref: '#/components/schemas/PaiResponse' } } } }
        '400': { description: Dados inválidos, content: { application/json: { schema: { $ref: '#/components/schemas/Erro' } } } }
        '401': { description: Sem login }
        '403': { description: Sem permissão }
        '409': { description: Nome repetido }
  /pais/{id}:
    parameters:
      - { name: id, in: path, required: true, schema: { type: integer, format: int64 } }
    get:
      summary: Busca por id
      security: []
      responses:
        '200': { description: OK }
        '404': { description: Não encontrado }
```
Para conferir, cole em https://editor.swagger.io.

3. **README.md**: como rodar (criar o banco, `application-local.properties`, `mvnw spring-boot:run`), tabela de rotas e perfis, migrations.

---

## 14. Fase 11: conferência final e GitHub

1. **Recrie o banco do zero** e rode. As migrations precisam criar tudo sozinhas.
   ```sql
   DROP DATABASE renan;
   CREATE DATABASE renan;
   ```
   (Rode no pgAdmin, conectado no banco `postgres`, com a aplicação **parada**.)
2. Teste no Postman: um sucesso de cada rota + 400, 401, 403, 404, 409.
3. **Ctrl+Shift+F** procurando a sua senha: não pode aparecer em nenhum arquivo que vai para o GitHub.
4. Envie:
   ```bash
   git add .
   git commit -m "Entrega final"
   git branch -M main
   git remote add origin https://github.com/SEU_USUARIO/SEU_REPO.git
   git push -u origin main
   ```
5. Abra o link do repositório numa **aba anônima** para confirmar que está acessível.

---

## 15. Testar no Postman

**Montar uma requisição:**
1. **+** (nova aba).
2. Escolha o método (GET/POST/PUT/PATCH/DELETE) e digite a URL: `http://localhost:8080/pais`.
3. Login: aba **Authorization** → **Basic Auth** → e-mail e senha. Para rota pública: **No Auth**.
4. Corpo (POST/PUT/PATCH): aba **Body** → **raw** → troque *Text* por **JSON** → cole o JSON.
5. **Send** e confira o status no canto direito.

**Roteiro mínimo de testes:**

| # | Requisição | Login | Esperado |
|---|---|---|---|
| 1 | `POST /pais` `{"nome":"A"}` | ADMIN | 201 |
| 2 | `POST /pais` `{"nome":"a"}` | ADMIN | 409 (repetido) |
| 3 | `POST /pais` `{"nome":""}` | ADMIN | 400 |
| 4 | `GET /pais` | nenhum | 200 |
| 5 | `POST /usuarios/registro` `{"nome":"Maria","email":"maria@x.com","senha":"senha123"}` | nenhum | 201 |
| 6 | `POST /filhos` `{"nome":"F1","paiId":1}` | Maria | 201 |
| 7 | `POST /filhos` `{"nome":"F2","paiId":999}` | Maria | 404 |
| 8 | `POST /filhos` `{"nome":"F3","paiId":1}` | nenhum | 401 |
| 9 | `GET /pais/1/filhos` | nenhum | 200 |
| 10 | `DELETE /filhos/1` | Maria | 403 |
| 11 | `DELETE /pais/1` | ADMIN | 409 (tem filho) |
| 12 | `DELETE /filhos/1` | ADMIN | 204 |
| 13 | `DELETE /pais/1` | ADMIN | 204 |
| 14 | `GET /pais/999` | nenhum | 404 |

**Cuidados:**
- Ao trocar de requisição, confira a aba **Authorization**.
- Sem escolher **JSON** no Body, a API responde 415.

---

## 16. Erros comuns e como resolver

Ao subir, procure no console a linha **`Caused by:`**.

| Mensagem | Causa | Solução |
|---|---|---|
| `Connection refused` | Postgres desligado | Serviços do Windows → `postgresql-x64-…` → **Iniciar** |
| `no password was provided` | Não achou o `application-local.properties` | Arquivo em `src/main/resources/`, nome exato |
| `password authentication failed` | Senha errada | A mesma usada no pgAdmin |
| `database "renan" does not exist` | Banco não criado | pgAdmin → **Databases → Create → Database** |
| `Migration checksum mismatch` | Editou uma migration que já rodou | Recrie o banco |
| `Found non-empty schema(s) … without schema history table` | Tabelas criadas à mão | Recrie o banco |
| `Schema-validation: missing table/column` | Entidade ≠ migration | Compare `@Table`/`@Column`/atributos com o SQL |
| `Schema-validation: wrong column type` | Tipo Java ≠ tipo SQL | Veja a tabela de tipos na Fase 2 |
| `No property 'x' found for type 'Y'` | Método do repository com nome errado | `findBy…` tem que usar o nome exato do atributo |
| `null value in column "id"` | Migration sem `BIGSERIAL` | Use `BIGSERIAL PRIMARY KEY` |
| `Port 8080 was already in use` | A aplicação já está rodando | Pare a outra execução (botão vermelho ■) |
| `Parameter 0 of constructor … required a bean … that could not be found` | Faltou `@Service`/`@Component`/`@Repository` | Anote a classe |
| Postman `Could not send request` | A aplicação não está rodando | Rode e espere o `Started` |
| Todo POST dá 403 | Faltou `csrf.disable()` | Confira o `SecurityConfig` |
| Tudo dá 401 | Segurança definitiva sem `permitAll` nas rotas públicas | Confira as regras e a ordem delas |

---

## 17. Renomear no IntelliJ

1. **Shift+F6** no nome da classe ou do atributo → novo nome → **Enter** → marque **renomear relacionados** → **OK**.
2. O Rename **não** troca textos entre aspas: `@RequestMapping("/…")`, `@Table(name = "…")`, `@JoinColumn(name = "…")`, mensagens, rotas no `SecurityConfig`, arquivos `.sql`/`.yaml`/`.md`. **E nem os métodos `findBy…`**: renomeie esses também.
3. Para pegar o resto: **Ctrl+Shift+R** (Replace in Files) com **Match case** ligado.
4. Para conferir: **Ctrl+Shift+F** buscando o nome antigo.
5. Depois: recrie o banco (se as migrations mudaram) → **Build → Rebuild Project** → rode.

---

## 18. Colas rápidas

### Anotações

| Anotação | Onde | Para quê |
|---|---|---|
| `@Entity` / `@Table(name="")` | Entidade | É uma tabela / qual tabela |
| `@Id` + `@GeneratedValue(strategy = IDENTITY)` | Entidade | Chave primária gerada pelo banco |
| `@Column(nullable=false, length=100, unique=true)` | Entidade | Regras da coluna |
| `@ManyToOne` + `@JoinColumn(name="pai_id")` | Entidade (Filho) | Relacionamento N:1 |
| `@Enumerated(EnumType.STRING)` | Entidade | Salvar enum como texto |
| `@RestController` / `@RequestMapping("/x")` | Controller | Classe que responde HTTP com JSON / prefixo da rota |
| `@GetMapping` `@PostMapping` `@PutMapping` `@PatchMapping` `@DeleteMapping` | Controller | Método HTTP |
| `@RequestBody` / `@PathVariable` / `@Valid` | Controller | Corpo JSON / pedaço da URL / validar |
| `@Service` / `@Transactional` | Service | Componente de regra / transação no banco |
| `@NotBlank` `@NotNull` `@Size` `@Min` `@Max` `@Email` `@Positive` `@Pattern` | DTO | Validação |
| `@RestControllerAdvice` + `@ExceptionHandler` | Exception | Tratamento global de erros |
| `@Configuration` + `@Bean` | Config | Criar objetos que o Spring gerencia |

### Status HTTP

| Código | Quando | Como gerar |
|---|---|---|
| 200 OK | Consulta/atualização ok | `ResponseEntity.ok(...)` |
| 201 Created | Criou | `ResponseEntity.created(uri).body(...)` |
| 204 No Content | Excluiu | `ResponseEntity.noContent().build()` |
| 400 Bad Request | Dados inválidos / JSON quebrado | `@Valid` + handler |
| 401 Unauthorized | Sem login / senha errada | Spring Security |
| 403 Forbidden | Sem permissão | Spring Security (`hasRole`) |
| 404 Not Found | Não existe | `throw new RecursoNaoEncontradoException(...)` |
| 409 Conflict | Regra de negócio violada | `throw new RegraNegocioException(...)` |
| 500 | Erro inesperado | Handler genérico |

### Métodos HTTP

| Método | Uso | Corpo |
|---|---|---|
| GET | Buscar/listar | Não |
| POST | Criar | Sim, completo |
| PUT | Substituir tudo | Sim, completo |
| PATCH | Alterar parte | Sim, só os campos que mudam |
| DELETE | Excluir | Não |

---

## 19. Perguntas da apresentação

**Por que separar Controller, Service e Repository?**
Cada um tem uma responsabilidade: o controller cuida do HTTP, o service das regras e o repository do banco. Isso facilita a manutenção e o teste, e a mesma regra pode ser reaproveitada.

**Por que usar DTO em vez da entidade?**
Para controlar o que entra (o cliente não manda o id, a validação fica no DTO) e o que sai (nunca devolver a senha). Também deixa o contrato da API independente do banco.

**O que é o Flyway? Por que não deixar o Hibernate criar as tabelas?**
O Flyway versiona o banco: cada mudança é um arquivo V1, V2… que roda uma vez só, em ordem. Assim o banco pode ser recriado igual em qualquer máquina. O Hibernate fica só validando (`ddl-auto=validate`).

**Por que não editar uma migration que já rodou?**
O Flyway guarda um checksum de cada uma. Se o arquivo muda, ele acusa erro. O certo é criar uma nova migration.

**Como funciona o relacionamento?**
`@ManyToOne` no Filho: muitos filhos para um pai. No banco, é a coluna `pai_id` com chave estrangeira. No Java, o Filho guarda o objeto Pai. O DTO recebe só o `paiId`, e o service busca o Pai no banco (ou devolve 404).

**Diferença entre PUT e PATCH?**
PUT substitui o recurso inteiro (todos os campos são obrigatórios). PATCH altera só os campos enviados.

**Diferença entre 401 e 403?**
401: "não sei quem você é" (sem login ou login errado). 403: "sei quem você é, mas você não tem permissão".

**Como as senhas são guardadas?**
Com hash BCrypt (`passwordEncoder.encode`). Não dá para reverter. No login, o BCrypt compara a senha digitada com o hash.

**Por que desligar o CSRF?**
CSRF protege sites que usam cookie de sessão. Esta API é stateless e manda o login em cada requisição (HTTP Basic), então o CSRF não se aplica. Se ficasse ligado, todo POST daria 403.

**Como os erros viram JSON?**
O service lança uma exceção (ex.: `RecursoNaoEncontradoException`). O `@RestControllerAdvice` (`GlobalExceptionHandler`) captura e devolve o status certo com um JSON padronizado. Os controllers não precisam de try/catch.

**O que é injeção de dependência?**
Em vez de fazer `new Repository()`, a classe pede o que precisa no construtor, e o Spring entrega o objeto pronto.

**Para que serve o `@Transactional`?**
Tudo dentro do método vira uma transação: se der erro no meio, o banco desfaz tudo (rollback).