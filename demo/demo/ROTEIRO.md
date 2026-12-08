# Roteiro: como construir a API do zero (qualquer tema)

Este roteiro segue a ordem que **menos dá erro**: cada fase usa o que a anterior criou. No fim de cada fase há um **CHECKPOINT**: rode a aplicação e só avance se ela subir sem erro. Se quebrar, você sabe que o problema está no que acabou de escrever.

---

## Plano para 2h30: sempre ter algo que funciona

A estratégia é a **fatia vertical**. Em vez de fazer todas as entidades de uma vez, camada por camada, você termina **uma entidade inteira funcionando** (do banco ao Postman) e só depois começa a próxima. Assim, a qualquer momento existe uma versão que roda.

E a cada marco você **salva no Git**. Se algo quebrar depois e você não achar o erro, volta para a última versão boa em segundos.

| Horário | O que fazer | Marco: o que você tem funcionando | Nota estimada* |
|---|---|---|---|
| 0:00 – 0:10 | Fase 0 (planejar no papel, **5 min no máximo**) + Fase 1 (config, banco, segurança provisória) | App sobe vazia | — |
| 0:10 – 0:55 | **Só o Pai**, completo: migration, entidade, repository, DTOs, **pasta `exception/` copiada**, service, controller | **MARCO 1:** CRUD do Pai com DTO, validação e 404/400/409 | 5 – 6 |
| 0:55 – 1:30 | **O Filho com relacionamento**: migration V2, `@ManyToOne`, DTO com `paiId`, service usando `paiService.buscarEntidade`, controller, regra "não excluir Pai com Filhos" | **MARCO 2:** duas entidades relacionadas | 7 |
| 1:30 – 2:10 | **Segurança**: **copie a pasta `security/`**, a entidade `Usuario`, o `Perfil`, o `UsuarioRepository`, o `UsuarioService`, o `UsuarioController` e a migration do usuário; depois **só ajuste as rotas** no `SecurityConfig` | **MARCO 3:** API protegida com perfis | 8 – 9 |
| 2:10 – 2:20 | Acabamento mínimo: `openapi.yaml` copiado e com os nomes trocados, README curto. PATCH só se sobrar tempo | **MARCO 4:** completo | 9 – 10 |
| 2:20 – 2:30 | **Reserva**: recriar o banco do zero, testar no Postman, `git push`, conferir o link | Entrega | — |

**Com 2h30 não há folga para escrever do zero o que é igual em qualquer tema.** Escreva à mão só o que muda: migrations, entidades, DTOs, services e controllers do tema. O resto, copie e adapte.

\* Estimativas próprias, não do professor: servem só para mostrar que cada marco já vale nota sozinho.

### Salvar a cada marco (Git)

Uma vez só, no começo, no terminal do IntelliJ (aba **Terminal**, na pasta do projeto):
```bash
git init
```
A cada marco que funcionou:
```bash
git add .
git commit -m "Marco 1 - CRUD do Pai funcionando"
```
Quebrou tudo e não acha o erro? Volte para o último marco:
```bash
git checkout .        # desfaz as alterações nos arquivos que já existiam
git clean -fd         # apaga os arquivos novos criados depois do marco
```
(Antes do `git clean`, confira o que vai sumir com `git clean -nd`.)

### Regras de ouro durante a prova

1. **Estourou o horário de uma fase? Pare e vá para a próxima.** Uma fase pela metade e que não roda vale menos que nada, então volte ao último marco.
2. **Rode a aplicação a cada arquivo novo.** Erro encontrado cedo leva 1 minuto; depois de 10 arquivos, leva 20.
3. **Copie o que não muda de tema**: `exception/`, `security/`, `Usuario`/`Perfil`/`UsuarioService`/`UsuarioController`, `.gitignore`, `openapi.yaml` (só troque os nomes). Isso economiza mais de 40 minutos.
4. **Não fique preso mais de 10 minutos num erro.** Leia a linha `Caused by:`; se não resolver, comente o trecho problemático e siga.
5. **Os últimos 15 minutos são sagrados**: testar do zero e fazer o push. Uma entrega que não chegou no GitHub vale zero.

---

Nos exemplos, **Pai** e **Filho** são as duas entidades do tema. Exemplos:

| Tema | Pai (1) | Filho (N) |
|---|---|---|
| Escola (este projeto) | Turma | Aluno |
| Loja | Categoria | Produto |
| Biblioteca | Autor | Livro |
| Clínica | Médico | Consulta |

---

## Fase 0: Ler o enunciado e planejar (10 min, no papel)

Antes de abrir a IDE, anote:

1. **Entidades** e os **campos** de cada uma (com tipos: texto, número, data).
2. **Relacionamento**: quem é o "um" e quem é o "muitos"? A chave estrangeira fica no **muitos** (Filho).
3. **Validações**: o que é obrigatório, tamanho máximo, mínimo e máximo de números.
4. **Regras de negócio**: ex.: "nome não pode repetir", "não pode excluir Pai que tem Filhos".
5. **Perfis**: o que é público, o que precisa de login, o que é só ADMIN.

Esse rascunho vira a sua lista de tarefas.

---

## Fase 1: Configuração e banco (10 min)

1. Crie o banco no pgAdmin: **Databases → Create → Database** (ex.: `renan`).
2. Em `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/renan
   spring.datasource.username=postgres
   spring.datasource.password=${DB_PASSWORD:}
   spring.flyway.enabled=true
   spring.jpa.hibernate.ddl-auto=validate
   spring.config.import=optional:classpath:application-local.properties
   ```
3. Crie `src/main/resources/application-local.properties` com a senha real (e coloque no `.gitignore`):
   ```properties
   spring.datasource.password=SUA_SENHA
   ```
4. **Segurança provisória.** Sem isso, o Spring Security bloqueia tudo e você não consegue testar. Crie `security/SecurityConfig.java`:
   ```java
   @Configuration
   public class SecurityConfig {
       @Bean
       SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
           http.csrf(c -> c.disable())
               .authorizeHttpRequests(a -> a.anyRequest().permitAll());
           return http.build();
       }
   }
   ```

**CHECKPOINT:** rode. Tem que aparecer `Started DemoApplication`.

---

## Fase 2: Migration (10 min)

Arquivo `src/main/resources/db/migration/V1__criacao_das_tabelas.sql` (V maiúsculo e **dois** underlines):

```sql
CREATE TABLE pai (
    id   BIGSERIAL    PRIMARY KEY,          -- BIGSERIAL = o banco gera o id
    nome VARCHAR(100) NOT NULL,
    CONSTRAINT uk_pai_nome UNIQUE (nome)
);

CREATE TABLE filho (
    id      BIGSERIAL    PRIMARY KEY,
    nome    VARCHAR(100) NOT NULL,
    pai_id  BIGINT       NOT NULL,
    CONSTRAINT fk_filho_pai FOREIGN KEY (pai_id) REFERENCES pai (id)
);
```

Regras:
- O **Pai** é criado **antes** do Filho, porque o Filho aponta para ele.
- Migration que já rodou **não se edita**. Para mudar algo, crie uma `V2__...sql`. Se ainda estiver só treinando, apague e recrie o banco.

**CHECKPOINT:** rode e confira as tabelas no pgAdmin (botão direito em **Tables → Refresh**).

---

## Fase 3: Entidades (10 min)

`entity/Pai.java`:
```java
@Entity
@Table(name = "pai")
public class Pai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nome;

    // getters e setters (Alt+Insert no IntelliJ -> Getter and Setter)
}
```

`entity/Filho.java`:
```java
@Entity
@Table(name = "filho")
public class Filho {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @ManyToOne(optional = false)                 // MUITOS filhos para UM pai
    @JoinColumn(name = "pai_id", nullable = false) // coluna da chave estrangeira
    private Pai pai;

    // getters e setters
}
```

Regra: cada atributo tem que bater com uma coluna da migration. `nomeCompleto` no Java corresponde a `nome_completo` no banco.

**CHECKPOINT:** rode. Se aparecer `Schema-validation: missing column`, a entidade e a migration não batem.

---

## Fase 4: Repositories (5 min)

```java
public interface PaiRepository extends JpaRepository<Pai, Long> {
    boolean existsByNomeIgnoreCase(String nome);
}

public interface FilhoRepository extends JpaRepository<Filho, Long> {
    List<Filho> findByPaiId(Long paiId);
    boolean existsByPaiId(Long paiId);
}
```

O nome do método vira a consulta SQL. `findByPaiId` significa "WHERE pai_id = ?".

---

## Fase 5: DTOs (15 min)

Para cada entidade, crie um **Request** (o que entra, com validação) e um **Response** (o que sai).

`dto/FilhoRequestDTO.java`:
```java
public class FilhoRequestDTO {
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    @NotNull(message = "O pai é obrigatório (informe paiId)")
    private Long paiId;              // só o NÚMERO do pai

    // getters e setters
}
```

`dto/FilhoResponseDTO.java`:
```java
public class FilhoResponseDTO {
    private Long id;
    private String nome;
    private Long paiId;
    private String paiNome;

    public FilhoResponseDTO(Long id, String nome, Long paiId, String paiNome) { ... }

    public static FilhoResponseDTO de(Filho f) {
        return new FilhoResponseDTO(f.getId(), f.getNome(),
                f.getPai().getId(), f.getPai().getNome());
    }
    // só getters
}
```

Anotações mais usadas:
- `@NotBlank`: texto obrigatório;
- `@NotNull`: número ou objeto obrigatório;
- `@Size(max=)`: tamanho do texto;
- `@Min` / `@Max`: faixa de números;
- `@Email`: formato de e-mail;
- `@Positive`: número maior que zero.

---

## Fase 6: Exceções e tratamento de erros (10 min)

Copie a pasta `exception/` deste projeto. Ela tem:
- `RecursoNaoEncontradoException` → **404**;
- `RegraNegocioException` → **409**;
- `ErroResponse`, o formato padrão do JSON de erro;
- `GlobalExceptionHandler`, que transforma cada exceção no status certo. As validações (`@Valid`) viram **400**.

Esta parte **não muda de tema para tema**. Vale decorar.

---

## Fase 7: Services, com as regras de negócio (20 min)

Faça **primeiro o do Pai**, porque o do Filho usa ele.

```java
@Service
public class PaiService {
    private final PaiRepository repository;
    public PaiService(PaiRepository repository) { this.repository = repository; }

    @Transactional
    public PaiResponseDTO salvar(PaiRequestDTO dto) {
        if (repository.existsByNomeIgnoreCase(dto.getNome())) {
            throw new RegraNegocioException("Já existe com esse nome");     // 409
        }
        Pai p = new Pai();
        p.setNome(dto.getNome().trim());
        return PaiResponseDTO.de(repository.save(p));
    }

    public Pai buscarEntidade(Long id) {                       // público: o FilhoService usa
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Não encontrado")); // 404
    }
    // listar, buscarPorId, atualizar, excluir...
}
```

No `FilhoService`, o número que veio no DTO vira o **objeto** Pai:
```java
Pai pai = paiService.buscarEntidade(dto.getPaiId());   // 404 se não existir
filho.setPai(pai);
```

Checklist de métodos por service:
- `salvar`;
- `listar`;
- `buscarPorId`;
- `atualizar` (PUT);
- `atualizarParcial` (PATCH, se pedir);
- `excluir`;
- `buscarEntidade` (auxiliar).

---

## Fase 8: Controllers (15 min)

```java
@RestController
@RequestMapping("/filhos")
public class FilhoController {
    private final FilhoService service;
    public FilhoController(FilhoService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<FilhoResponseDTO> salvar(@Valid @RequestBody FilhoRequestDTO dto) {
        FilhoResponseDTO criado = service.salvar(dto);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.getId()).toUri();
        return ResponseEntity.created(uri).body(criado);                        // 201
    }

    @GetMapping
    public ResponseEntity<List<FilhoResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());                             // 200
    }

    @GetMapping("/{id}")
    public ResponseEntity<FilhoResponseDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FilhoResponseDTO> atualizar(@PathVariable Long id,
                                                      @Valid @RequestBody FilhoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();                              // 204
    }
}
```

**CHECKPOINT:** rode e teste **tudo** no Postman (ainda sem login). Crie um Pai, crie um Filho, liste, busque um id que não existe (404), mande dados inválidos (400) e um nome repetido (409).

> Nesta fase você já tem a **maior parte da nota**: camadas, CRUD, DTOs, validação, erros e status.

---

## Fase 9: Segurança de verdade (30 min)

1. **Migration V2**, criando a tabela `usuario` (copie a V3 deste projeto).
2. Entidade `Usuario` + enum `Perfil` (ADMIN, USER) + `UsuarioRepository` com `findByEmail` e `existsByEmail`.
3. `UsuarioService` com `registrar`, que **guarda a senha com `passwordEncoder.encode(...)`** (BCrypt).
4. `UsuarioDetailsService`, que ensina o Spring a buscar o usuário pelo e-mail no banco.
5. `UsuarioController` com `POST /usuarios/registro` (público).
6. Troque o `SecurityConfig` provisório pelo definitivo, com as regras de acesso:
   ```java
   .requestMatchers(HttpMethod.POST, "/usuarios/registro").permitAll()
   .requestMatchers(HttpMethod.GET, "/pais/**", "/filhos/**").permitAll()
   .requestMatchers(HttpMethod.DELETE, "/filhos/*").hasRole("ADMIN")
   .requestMatchers("/pais/**").hasRole("ADMIN")
   .anyRequest().authenticated()
   ```
   E também `.httpBasic(...)` e o `@Bean PasswordEncoder` com `new BCryptPasswordEncoder()`.
7. `ErroSegurancaHandler`, para o 401 e o 403 saírem em JSON, e `AdminInicial`, para criar o primeiro ADMIN.

A ordem das regras importa: a **primeira** que combinar com a requisição é a que vale. Por isso as específicas vêm antes das gerais.

**CHECKPOINT:**
- rota protegida sem login → **401**;
- USER tentando ação de ADMIN → **403**;
- ADMIN → funciona.

---

## Fase 10: Acabamento (20 min)

1. **PATCH**, se o tema tiver uma atualização parcial natural (ex.: trocar o Filho de Pai, mudar um status).
2. **`openapi.yaml`** na raiz: copie o deste projeto e troque os nomes, os campos e as rotas.
3. **README**: como rodar, rotas, perfis.
4. **`.gitignore`**: tem que ter `application-local.properties` e `target/`.

---

## Fase 11: Conferência final (10 min)

1. **Recrie o banco do zero** (`DROP DATABASE` / `CREATE DATABASE`) e rode. As migrations precisam funcionar num banco vazio.
2. Faça o roteiro do Postman do README.
3. Confira que **nenhuma senha real** está no código: procure (Ctrl+Shift+F) pela sua senha.
4. Suba para o GitHub:
   ```bash
   git init
   git add .
   git commit -m "API completa"
   git remote add origin https://github.com/SEU_USUARIO/SEU_REPO.git
   git push -u origin main
   ```
   Abra o link numa aba anônima para conferir se o repositório está acessível.

---

## Se o tempo estiver acabando: o que priorizar

| Prioridade | O que | Por quê |
|---|---|---|
| 1 | Fases 1 a 3 (banco, migration, entidades) | Sem isso nada roda |
| 2 | Fases 4, 5, 7 e 8 (CRUD com DTO e validação) | É a maior parte dos critérios |
| 3 | Fase 6 (erros 404, 400, 409) | É curta e vale bastante |
| 4 | Fase 9 (segurança) | É longa, mas é um critério inteiro |
| 5 | Fase 10 (PATCH, openapi, README) | Acabamento |

**Uma API que roda com menos funcionalidades vale mais do que uma completa que não sobe.** Sempre volte ao último checkpoint que funcionava antes de continuar.
