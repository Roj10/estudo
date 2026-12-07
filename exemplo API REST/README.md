# Exemplo API REST — Frota de Veículos e Agendamentos

Projeto de estudo: Java 17 + Spring Boot 3.3 + PostgreSQL + Flyway + Spring Security (HTTP Basic).
Todo o código do projeto está comentado, explicando o que cada parte faz.
As imagens da pasta `imagens/` são ilustrações (não prints reais) do que você deve ver em cada etapa.

## Início rápido

1. No PostgreSQL, crie o banco vazio: `CREATE DATABASE frota_db;`
2. Confira usuário e senha do PostgreSQL em `src/main/resources/application.properties`.
3. Abra esta pasta na IDE (IntelliJ: File > Open > a pasta que tem o `pom.xml`) e espere o Maven baixar as dependências.
4. Rode a classe `FrotaApplication` (triângulo verde ao lado do `main`). Com o Maven instalado, também dá pelo terminal: `mvn spring-boot:run`
   (este projeto não tem o `mvnw`; onde o guia citar `./mvnw`, use a IDE ou `mvn`).
5. Teste no navegador: http://localhost:8080/status

Login da API (HTTP Basic): usuário `avaliador`, senha `senai123`.

---

# Guia Prático — API REST com Spring Boot (Frota de Veículos)

## Visão geral

Este guia monta, do zero, uma API REST completa em Spring Boot com um tema diferente do simulado: **Frota de Veículos e Agendamentos de uso**. A estrutura é a mesma, então serve de molde para qualquer tema da prova (sala/reserva, livro/empréstimo, quadra/agendamento, médico/consulta...).

### O que é uma API REST, em uma frase

É um programa que fica "escutando" pedidos pela internet (HTTP) e responde com dados em JSON. Não tem tela: quem usa é outro programa, ou você pelo Postman/Insomnia.

### A analogia do restaurante

Pense na aplicação como um restaurante. Cada camada tem um papel, e ninguém faz o trabalho do outro:

| Parte do código | No restaurante | O que faz de verdade |
| --- | --- | --- |
| **Controller** | Garçom | Recebe o pedido (requisição HTTP), entrega para a cozinha e devolve o prato (resposta). Não cozinha nada. |
| **Service** | Chef | Sabe as regras: "não serve carne mal passada", "mesa de 4 não cabe 6". Aqui ficam as regras de negócio. |
| **Repository** | Estoquista da despensa | Busca e guarda coisas no banco de dados. Não decide nada. |
| **Entity** | Ingrediente guardado na despensa | Representa uma linha de uma tabela do banco. |
| **DTO** | Cardápio e prato montado | O formato do que o cliente pede (Request) e do que recebe (Response). O cliente nunca entra na despensa. |
| **Migration (Flyway)** | Planta da despensa | Scripts SQL que criam as prateleiras (tabelas) na ordem certa. |
| **Security** | Segurança na porta | Só deixa entrar quem tem usuário e senha. |
| **Exception Handler** | Gerente | Quando algo dá errado, explica educadamente para o cliente o que houve (com o código HTTP certo). |

![Caminho de uma requisição pelas camadas](imagens/00-fluxo-requisicao.png)

O pedido sempre segue da esquerda para a direita. Se faltar senha, o Security barra na porta (401); se uma regra falhar, o service lança uma exceção e o tratador devolve o código certo.

### O tema de exemplo e a tradução do simulado

Uma empresa tem veículos (carros, vans, ônibus) e funcionários agendam o uso deles. Um veículo pode ter vários agendamentos; cada agendamento é de um único veículo. Não pode haver dois agendamentos do mesmo veículo no mesmo horário.

| No simulado | Neste guia | Para que serve |
| --- | --- | --- |
| Sala | Veiculo | O "lado 1" da relação (o recurso que é reservado) |
| nome | modelo | Texto obrigatório |
| localizacao | placa | Texto obrigatório |
| capacidade | capacidade (passageiros) | Número maior que zero, limite de pessoas |
| ativa | ativo | true/false: aceita novos agendamentos? |
| Reserva | Agendamento | O "lado N" da relação |
| responsavel / emailResponsavel | motorista / emailMotorista | Nome e e-mail validado |
| quantidadeParticipantes | quantidadePassageiros | Não pode passar da capacidade |
| dataHoraInicio / dataHoraFim | dataHoraInicio / dataHoraFim | Período, início antes do fim |
| finalidade | destino | Texto obrigatório |
| AGENDADA / CANCELADA / CONCLUIDA | AGENDADO / CANCELADO / CONCLUIDO | Status (enum) |
| /reservas/{id}/cancelamento | /agendamentos/{id}/cancelamento | Mudar status para cancelado |

Na prova, troque os nomes e mantenha o esqueleto. A lógica (relação 1 para N, validação de capacidade, conflito de horário, cancelamento) é praticamente sempre a mesma.

## Ordem de construção e plano de tempo (2h30)

Construa **de baixo para cima**: primeiro o banco, depois quem conversa com o banco, por último quem conversa com o cliente. Assim cada peça nova já tem onde se apoiar.

| # | Etapa | Tempo sugerido | Ao terminar, você deve conseguir... |
| --- | --- | --- | --- |
| 1 | Criar projeto + `application.properties` | 10 min | Projeto abre sem erro vermelho |
| 2 | Migrations V1 e V2 | 10 min | Rodar a aplicação e ver as tabelas criadas no banco |
| 3 | Entidades + enum | 15 min | Compilar sem erro |
| 4 | Repositories | 10 min | Compilar sem erro |
| 5 | DTOs com validações | 15 min | Compilar sem erro |
| 6 | Exceções + tratador de erros | 10 min | Compilar sem erro |
| 7 | Services (regras de negócio) | 30 min | Compilar sem erro |
| 8 | Controllers | 15 min | Chamar `/status` e cadastrar um veículo |
| 9 | Security | 10 min | `/status` sem senha, resto pedindo senha |
| 10 | Testar tudo no Postman/Insomnia | 20 min | Passar pelo checklist final |
|  | Folga para imprevistos | 5 min |  |

**Dica de ouro:** rode a aplicação depois da etapa 2. Se as migrations rodarem, metade dos problemas de banco já foi descartada. E faça a etapa 9 (Security) por último: com ela ligada, todo teste precisa de usuário e senha, o que atrasa os testes intermediários.

Atenção: só de adicionar a dependência do Spring Security, **todas** as rotas passam a pedir senha (com um usuário `user` e senha aleatória impressa no console). Se quiser testar antes da etapa 9, use essa senha do console ou deixe para adicionar a dependência no final.

## Passo 1 — Criar o projeto e as pastas

O projeto nasce no Spring Initializr (pela IDE, IntelliJ ou VS Code, ou copiando o `pom.xml` de um projeto feito em aula). Escolha **Maven**, **Java 17** (ou 21) e estas dependências:

| Dependência no Initializr | Para que serve | Exemplo do dia a dia |
| --- | --- | --- |
| Spring Web | Cria o servidor e permite os controllers receberem requisições HTTP e devolverem JSON | O balcão de atendimento |
| Spring Data JPA | Faz o Java conversar com o banco sem escrever SQL na mão (repositories) | O estoquista |
| Validation | Permite usar `@NotBlank`, `@Email`, `@Positive` nos DTOs | O fiscal que confere se o formulário veio preenchido |
| Spring Security | Exige usuário e senha | O segurança da porta |
| Flyway Migration | Roda os scripts SQL que criam as tabelas | O pedreiro que segue a planta |
| PostgreSQL Driver | O "cabo" que liga o Java ao PostgreSQL | O cabo do telefone |

### O pom.xml (a lista de compras do projeto)

O `pom.xml` diz ao Maven quais bibliotecas baixar. As dependências ficam assim:

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.3.5</version>
</parent>

<properties>
    <java.version>17</java.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-database-postgresql</artifactId>
    </dependency>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

**Pegadinha clássica:** no Spring Boot 3.3 ou mais novo, o Flyway precisa também do `flyway-database-postgresql`. Sem ele, a aplicação não sobe e mostra o erro *"Unsupported Database: PostgreSQL"*. O Initializr já adiciona sozinho quando você marca Flyway + PostgreSQL; se montar o `pom.xml` na mão, não esqueça.

### Estrutura de pastas (uma pasta por camada)

![Estrutura de pastas](imagens/01-estrutura-pastas.png)

```
src/main/java/br/com/exemplo/frota/
├── FrotaApplication.java        ← classe que liga tudo (já vem pronta)
├── config/       SecurityConfig.java
├── controller/   StatusController, VeiculoController, AgendamentoController
├── dto/          VeiculoRequest, VeiculoResponse, AgendamentoRequest,
│                 AgendamentoResponse, CancelamentoResponse
├── entity/       Veiculo, Agendamento, StatusAgendamento (enum)
├── exception/    RecursoNaoEncontradoException, RegraNegocioException,
│                 ConflitoException, TratadorDeErros
├── repository/   VeiculoRepository, AgendamentoRepository
└── service/      VeiculoService, AgendamentoService

src/main/resources/
├── application.properties
└── db/migration/
    ├── V1__criar_tabela_veiculos.sql
    └── V2__criar_tabela_agendamentos.sql
```

Por que separar em pastas? O corretor avalia "arquitetura em camadas" (10 pontos). Pastas com nomes claros mostram de cara que cada coisa está no seu lugar.

As pastas precisam ficar **dentro** do pacote da classe `FrotaApplication` (ou abaixo dele). O Spring só "enxerga" as classes que estão no mesmo pacote ou em subpacotes da classe principal. Se criar `controller` fora dele, as rotas simplesmente não existem (erro 404 em tudo).

## Passo 2 — application.properties e o banco

O `application.properties` é o "painel de configurações" da aplicação: diz onde está o banco, com qual usuário entrar e como o Hibernate e o Flyway devem se comportar.

Antes de tudo, crie o banco **vazio** no PostgreSQL (pelo pgAdmin ou pelo terminal). Só o banco, nenhuma tabela:

```sql
CREATE DATABASE frota_db;
```

Depois, o arquivo `src/main/resources/application.properties`:

```properties
spring.application.name=frota

# Conexão com o PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/frota_db
spring.datasource.username=postgres
spring.datasource.password=postgres

# Hibernate NÃO cria nem altera tabelas: quem faz isso é o Flyway
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true

# Flyway roda as migrations sozinho ao iniciar
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
```

| Linha | O que faz |
| --- | --- |
| `datasource.url` | Endereço do banco: `localhost` (sua máquina), porta `5432` (padrão do PostgreSQL), banco `frota_db` |
| `datasource.username` / `password` | Usuário e senha do **PostgreSQL** (não confundir com o usuário `avaliador` da API) |
| `ddl-auto=none` | Proíbe o Hibernate de mexer nas tabelas. O enunciado exige isso |
| `show-sql=true` | Mostra no console o SQL que o Hibernate executa. Ótimo para entender e achar erros. Opcional |
| `flyway.enabled=true` | Liga o Flyway (já é o padrão, mas deixar escrito mostra ao corretor que você sabe) |
| `flyway.locations` | Pasta onde ficam os arquivos `.sql` (também é o padrão) |

### Por que `ddl-auto=none` e não `update`?

Com `update` ou `create`, o Hibernate olha suas entidades e inventa as tabelas sozinho. Parece prático, mas: o enunciado **proíbe**, você perde o controle das restrições (CHECK, NOT NULL, FK) e não existe histórico de versões. Com o Flyway, cada mudança no banco vira um arquivo numerado, como os commits do Git.

Alternativa aceita: `ddl-auto=validate`. O Hibernate não altera nada, só confere se as entidades batem com as tabelas e acusa erro na inicialização se não baterem. É mais rigoroso, porém qualquer diferença (por exemplo, `INTEGER` no banco e `Long` no Java) impede a aplicação de subir. Na prova, `none` é o mais seguro.

## Passo 3 — Migrations com Flyway

Migration é um arquivo `.sql` numerado que cria ou altera o banco. O Flyway roda cada um **uma única vez**, em ordem, e anota numa tabela própria (`flyway_schema_history`) o que já foi executado. É como uma receita em etapas: ele sabe em qual etapa parou.

### Regras do nome do arquivo (errar aqui faz o Flyway ignorar o arquivo)

```
V1__criar_tabela_veiculos.sql
│ │ └─ descrição (palavras separadas por _)
│ └─── DOIS underlines (__), não um
└───── V maiúsculo + número da versão
```

- Pasta: `src/main/resources/db/migration/`
- Versões em ordem crescente: V1, V2, V3...
- **Nunca edite uma migration que já rodou.** O Flyway guarda uma "assinatura" (checksum) de cada arquivo; se mudar, a aplicação não sobe (*"Migration checksum mismatch"*). Para corrigir, crie uma V3. No treino, se bagunçar tudo, apague e recrie o banco (`DROP DATABASE` + `CREATE DATABASE`).

### V1 — estrutura inicial (só os veículos)

```sql
CREATE TABLE veiculos (
    id          BIGSERIAL    PRIMARY KEY,
    modelo      VARCHAR(100) NOT NULL,
    placa       VARCHAR(10)  NOT NULL,
    capacidade  INTEGER      NOT NULL CHECK (capacidade > 0),
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE
);
```

### V2 — evolução: agendamentos ligados aos veículos

```sql
CREATE TABLE agendamentos (
    id                      BIGSERIAL    PRIMARY KEY,
    motorista               VARCHAR(100) NOT NULL,
    email_motorista         VARCHAR(150) NOT NULL,
    quantidade_passageiros  INTEGER      NOT NULL CHECK (quantidade_passageiros > 0),
    data_hora_inicio        TIMESTAMP    NOT NULL,
    data_hora_fim           TIMESTAMP    NOT NULL,
    destino                 VARCHAR(200) NOT NULL,
    status                  VARCHAR(20)  NOT NULL,
    veiculo_id              BIGINT       NOT NULL,

    CONSTRAINT fk_agendamento_veiculo
        FOREIGN KEY (veiculo_id) REFERENCES veiculos (id),
    CONSTRAINT ck_agendamento_periodo
        CHECK (data_hora_inicio < data_hora_fim),
    CONSTRAINT ck_agendamento_status
        CHECK (status IN ('AGENDADO', 'CANCELADO', 'CONCLUIDO'))
);

CREATE INDEX idx_agendamentos_veiculo ON agendamentos (veiculo_id);
```

![Tabelas criadas pelas migrations](imagens/02-migrations-tabelas.png)

### Peça por peça

| Trecho | O que significa |
| --- | --- |
| `BIGSERIAL PRIMARY KEY` | Número que o banco gera sozinho (1, 2, 3...) e identifica a linha. Atende "identificador gerado pela aplicação" |
| `NOT NULL` | Campo obrigatório também no banco (segunda barreira, além do DTO) |
| `CHECK (capacidade > 0)` | O banco recusa valores inválidos mesmo que alguém pule o Java |
| `TIMESTAMP` | Data + hora, sem fuso. Combina com `LocalDateTime` no Java |
| `status VARCHAR(20)` | O status é guardado como texto ("AGENDADO"), por causa do `@Enumerated(EnumType.STRING)` na entidade |
| `veiculo_id BIGINT` + `FOREIGN KEY` | **Aqui está o relacionamento.** Cada agendamento aponta para um veículo. O banco não deixa apontar para um veículo inexistente |
| `CREATE INDEX` | Um "índice de livro" para buscar agendamentos por veículo mais rápido. Opcional, mas mostra cuidado |

**Por que duas migrations e não uma?** O enunciado pede para mostrar a *evolução* do banco: primeiro existia só a tabela principal; depois o sistema "cresceu" e ganhou os agendamentos. Na prova, a lógica é a mesma: V1 = tabela do "lado 1", V2 = tabela do "lado N" com a chave estrangeira.

**Nomes das colunas:** no banco se usa `snake_case` (`email_motorista`); no Java, `camelCase` (`emailMotorista`). O Spring Boot converte um no outro automaticamente, então não precisa de `@Column(name = ...)`, desde que você siga esse padrão.

## Como rodar e verificar a aplicação

Rode a aplicação logo depois das migrations (Passo 3) e de novo a cada etapa concluída. Erro encontrado cedo é erro fácil de achar.

### Antes de começar: o que precisa estar instalado

| Ferramenta | Como conferir | O que deve aparecer |
| --- | --- | --- |
| Java (JDK 17 ou 21) | `java -version` no terminal | `version "17..."` ou `"21..."` |
| PostgreSQL rodando | Abrir o pgAdmin e conectar no servidor | Servidor conecta sem erro |
| IDE (IntelliJ ou VS Code com extensões Java/Spring) | Abrir o projeto | Sem sublinhados vermelhos no `pom.xml` |
| Postman ou Insomnia | Abrir o programa | — |

O Maven não precisa ser instalado à parte: o projeto do Initializr traz o `mvnw` (Maven Wrapper), e a IDE já tem o Maven embutido.

### Três formas de iniciar

1. **IntelliJ:** abra `FrotaApplication.java` e clique no triângulo verde ao lado de `public static void main`.
2. **VS Code:** abra `FrotaApplication.java` e clique em **Run** acima do método `main`.
3. **Terminal**, na pasta do projeto: `./mvnw spring-boot:run` (Linux/Mac) ou `mvnw.cmd spring-boot:run` (Windows).

Para parar: botão vermelho (quadrado) na IDE, ou `Ctrl + C` no terminal. **Pare antes de rodar de novo**: com duas cópias abertas, a segunda falha com *"Port 8080 was already in use"*.

### Como saber se deu certo (leia o console)

![Console ao rodar](imagens/03-console-ao-rodar.png)

Procure estas linhas no console, de cima para baixo:

| Linha no console (trecho) | O que significa |
| --- | --- |
| `Successfully validated 2 migrations` | O Flyway achou V1 e V2 |
| `Migrating schema "public" to version "1 - criar tabela veiculos"` | Rodou a V1 (só aparece na primeira vez, com banco vazio) |
| `Migrating schema "public" to version "2 - criar tabela agendamentos"` | Rodou a V2 |
| `Schema "public" is up to date. No migration necessary.` | Nas vezes seguintes: as migrations já tinham rodado. Normal |
| `Tomcat started on port 8080` | O servidor está no ar |
| `Started FrotaApplication in X seconds` | **Tudo certo.** Pode testar |

Se aparecer `APPLICATION FAILED TO START` ou uma exceção em vermelho, leia a **primeira** mensagem de erro (a linha com `Caused by:` mais abaixo costuma dizer a causa real) e procure na tabela "Erros que travam a prova", no fim deste guia.

### Confira no banco

No pgAdmin, abra `frota_db → Schemas → public → Tables` e clique em Refresh. Devem existir três tabelas: `veiculos`, `agendamentos` e `flyway_schema_history`. Esta última é o "caderno" do Flyway:

```sql
SELECT version, description, success FROM flyway_schema_history;
```

O resultado esperado são duas linhas (versões 1 e 2), ambas com `success = true`.

### Primeiro teste rápido

Com a aplicação rodando, abra no navegador `http://localhost:8080/status`. Deve aparecer `{"status":"online"}`. Se aparecer uma tela de login, a rota `/status` não foi liberada no Security (Passo 10).

### Os imports: como não travar neles

Os blocos de código deste guia trazem a linha `package` e todos os `import`. Ao digitar, a IDE ajuda:

- **IntelliJ:** `Alt + Enter` sobre o nome sublinhado em vermelho → *Import class*.
- **VS Code:** `Ctrl + .` sobre o nome → escolha o import.

Quando a IDE oferecer mais de uma opção, escolha esta:

| Nome | Import correto | Armadilha |
| --- | --- | --- |
| `@Entity`, `@Id`, `@Table`... | `jakarta.persistence.*` | `javax.persistence` é do Spring Boot 2 e não funciona no 3 |
| `@NotBlank`, `@Email`, `@Valid`... | `jakarta.validation.*` | Mesmo caso: nunca `javax.validation` |
| `@Transactional` | `org.springframework.transaction.annotation.Transactional` | Existe um `jakarta.transaction.Transactional` parecido; prefira o do Spring |
| `List` | `java.util.List` | Não use `java.awt.List` |
| `HttpStatus` | `org.springframework.http.HttpStatus` | — |
| `@Param` | `org.springframework.data.repository.query.Param` | — |
| `User` (no Security) | `org.springframework.security.core.userdetails.User` | — |

## Passo 4 — Entidades e enum

Uma **entidade** é uma classe Java que espelha uma tabela do banco: cada objeto é uma linha, cada atributo é uma coluna. Ela só é usada **dentro** da aplicação (service e repository). Nunca vai direto para o cliente; quem vai é o DTO.

### O enum de status

Um `enum` é uma lista fechada de valores. Com ele, é impossível o status virar "agendadoo" por erro de digitação: o Java só aceita os três valores escritos aqui.

```java
package br.com.exemplo.frota.entity;

public enum StatusAgendamento {
    AGENDADO,
    CANCELADO,
    CONCLUIDO
}
```

### Veiculo (o lado "1")

```java
package br.com.exemplo.frota.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "veiculos")
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String modelo;
    private String placa;
    private Integer capacidade;
    private Boolean ativo;

    // Getters e setters (no IntelliJ: Alt+Insert → Getter and Setter → selecionar todos)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public Integer getCapacidade() { return capacidade; }
    public void setCapacidade(Integer capacidade) { this.capacidade = capacidade; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}
```

### Agendamento (o lado "N")

```java
package br.com.exemplo.frota.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "agendamentos")
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String motorista;
    private String emailMotorista;          // coluna email_motorista
    private Integer quantidadePassageiros;  // coluna quantidade_passageiros
    private LocalDateTime dataHoraInicio;   // coluna data_hora_inicio
    private LocalDateTime dataHoraFim;      // coluna data_hora_fim
    private String destino;

    @Enumerated(EnumType.STRING)
    private StatusAgendamento status;

    @ManyToOne
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMotorista() { return motorista; }
    public void setMotorista(String motorista) { this.motorista = motorista; }

    public String getEmailMotorista() { return emailMotorista; }
    public void setEmailMotorista(String emailMotorista) { this.emailMotorista = emailMotorista; }

    public Integer getQuantidadePassageiros() { return quantidadePassageiros; }
    public void setQuantidadePassageiros(Integer quantidadePassageiros) { this.quantidadePassageiros = quantidadePassageiros; }

    public LocalDateTime getDataHoraInicio() { return dataHoraInicio; }
    public void setDataHoraInicio(LocalDateTime dataHoraInicio) { this.dataHoraInicio = dataHoraInicio; }

    public LocalDateTime getDataHoraFim() { return dataHoraFim; }
    public void setDataHoraFim(LocalDateTime dataHoraFim) { this.dataHoraFim = dataHoraFim; }

    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }

    public StatusAgendamento getStatus() { return status; }
    public void setStatus(StatusAgendamento status) { this.status = status; }

    public Veiculo getVeiculo() { return veiculo; }
    public void setVeiculo(Veiculo veiculo) { this.veiculo = veiculo; }
}
```

![Entidade e tabela](imagens/04-entidade-tabela.png)

### Cada anotação, em português

| Anotação | Tradução |
| --- | --- |
| `@Entity` | "Esta classe representa uma tabela" |
| `@Table(name = "veiculos")` | "A tabela se chama `veiculos`" (sem isso, ele procuraria `veiculo`) |
| `@Id` | "Este campo é a chave primária" |
| `@GeneratedValue(strategy = IDENTITY)` | "Quem gera o número é o banco" (combina com o `BIGSERIAL`) |
| `@Enumerated(EnumType.STRING)` | "Grave o nome do enum (`AGENDADO`), não a posição (0, 1, 2)". Sem isso, ele gravaria números, e a migration espera texto |
| `@ManyToOne` | "**Muitos** agendamentos para **um** veículo." É o relacionamento do enunciado |
| `@JoinColumn(name = "veiculo_id")` | "A coluna da chave estrangeira é `veiculo_id`" |

### Escolha dos tipos (vale nota em "modelagem")

| Dado | Tipo Java | Por quê |
| --- | --- | --- |
| id | `Long` | Combina com `BIGSERIAL`/`BIGINT` |
| capacidade, passageiros | `Integer` | Número inteiro. `Integer` (e não `int`) aceita `null`, o que permite a validação `@NotNull` detectar campo ausente |
| ativo | `Boolean` | Verdadeiro/falso |
| datas | `LocalDateTime` | Data + hora sem fuso, igual ao JSON `"2026-12-10T14:00:00"` |
| status | o `enum` | Lista fechada de valores |

### Por que NÃO colocar `@OneToMany` no Veiculo?

Dá para fazer o relacionamento nos dois sentidos (`List<Agendamento>` dentro de `Veiculo`), mas aqui não é necessário e cria problemas: ao transformar em JSON, veículo mostra agendamentos, que mostram veículo, que mostra agendamentos... um loop infinito (*StackOverflowError*). Basta o `@ManyToOne` do lado N: é ele que tem a chave estrangeira, e as buscas "agendamentos do veículo X" são feitas pelo repository.

**E o Lombok?** Ele gera getters/setters com `@Getter @Setter`. Pode usar se já usou em aula, mas é uma dependência a mais que às vezes dá problema de configuração na IDE. Gerar getters/setters pela IDE leva 5 segundos e nunca falha. Evite `@Data` em entidades.

## Passo 5 — Repositories e a consulta de conflito

O **repository** é a única camada que fala com o banco. Você escreve só uma *interface* e o Spring Data JPA cria a implementação sozinho.

### VeiculoRepository: vazio e já funciona

```java
package br.com.exemplo.frota.repository;

import br.com.exemplo.frota.entity.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
}
```

`JpaRepository<Veiculo, Long>` quer dizer "repositório de `Veiculo`, cujo id é `Long`". Só com isso você já ganha `save()`, `findAll()`, `findById()`, `deleteById()`, `existsById()`...

### AgendamentoRepository: filtros + conflito

```java
package br.com.exemplo.frota.repository;

import br.com.exemplo.frota.entity.Agendamento;
import br.com.exemplo.frota.entity.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    List<Agendamento> findByVeiculoId(Long veiculoId);

    List<Agendamento> findByStatus(StatusAgendamento status);

    List<Agendamento> findByVeiculoIdAndStatus(Long veiculoId, StatusAgendamento status);

    @Query("""
            SELECT COUNT(a) FROM Agendamento a
            WHERE a.veiculo.id = :veiculoId
              AND a.status = :status
              AND a.dataHoraInicio < :fim
              AND a.dataHoraFim > :inicio
              AND a.id <> :idIgnorado
            """)
    long contarConflitos(@Param("veiculoId") Long veiculoId,
                         @Param("status") StatusAgendamento status,
                         @Param("inicio") LocalDateTime inicio,
                         @Param("fim") LocalDateTime fim,
                         @Param("idIgnorado") Long idIgnorado);
}
```

### Métodos pelo nome (query methods)

O Spring lê o **nome** do método e monta o SQL. `findByVeiculoIdAndStatus` vira "busque onde `veiculo.id = ?` E `status = ?`". Os nomes precisam bater com os **atributos da entidade** (não com as colunas do banco): `Veiculo` + `Id` = o atributo `veiculo`, dentro dele o `id`. Se escrever errado (ex.: `findByVeiculosId`), a aplicação nem sobe.

### A consulta de conflito, explicada com a linha do tempo

![Regra de conflito de horários](imagens/05-conflito-horarios.png)

Dois períodos se sobrepõem quando **um começa antes do outro terminar, e termina depois do outro começar**:

```
novo.inicio < existente.fim   E   novo.fim > existente.inicio
```

Testando com um agendamento existente das 14:00 às 16:00:

| Novo período | início < 16:00? | fim > 14:00? | Conflito? |
| --- | --- | --- | --- |
| 13:00 – 15:00 | sim | sim | **Sim** |
| 14:30 – 15:30 | sim | sim | **Sim** |
| 15:00 – 17:00 | sim | sim | **Sim** |
| 14:00 – 16:00 | sim | sim | **Sim** |
| 12:00 – 14:00 | sim | não (14:00 não é maior que 14:00) | Não |
| 16:00 – 18:00 | não (16:00 não é menor que 16:00) | sim | Não |

Repare que se usa `<` e `>` (e não `<=` e `>=`). É isso que permite um agendamento terminar às 14:00 e outro começar às 14:00, exatamente como o enunciado pede.

| Linha da consulta | Para que serve |
| --- | --- |
| `a.veiculo.id = :veiculoId` | Só olha agendamentos do **mesmo veículo** |
| `a.status = :status` | O service passa `AGENDADO`: agendamentos cancelados ou concluídos **não** bloqueiam |
| `a.dataHoraInicio < :fim AND a.dataHoraFim > :inicio` | A regra de sobreposição acima |
| `a.id <> :idIgnorado` | Na **atualização**, ignora o próprio agendamento (senão ele conflitaria consigo mesmo). Na criação, o service passa `0`, que nenhum registro tem |
| `SELECT COUNT(a)` | Devolve quantos conflitos existem. Se for maior que 0, há conflito |

Isso é **JPQL**, não SQL puro: usa o nome da classe (`Agendamento`) e dos atributos (`dataHoraInicio`), não da tabela e das colunas. O `:nome` é um parâmetro preenchido pelo `@Param("nome")`.

A consulta roda **no banco** com os dados persistidos, como o enunciado exige. A alternativa ruim seria fazer `findAll()` e comparar tudo num `for` em Java: funciona, mas é lento e perde pontos em "persistência e consultas".

## Passo 6 — DTOs e validações

**DTO** (Data Transfer Object) é o "formulário" que circula entre o cliente e a API. Existem dois tipos:

- **Request**: o que o cliente *envia*. Não tem `id` (o banco gera) nem `status` (o sistema define).
- **Response**: o que a API *devolve*. Mostra só o que o enunciado pede.

![DTOs de entrada e saída](imagens/06-dtos.png)

### Por que não devolver a entidade direto?

1. **Segurança:** se a entidade tiver um campo interno (ex.: senha), ele vazaria no JSON.
2. **Controle:** o cliente poderia mandar `"status": "CONCLUIDO"` ou `"id": 99` no cadastro e bagunçar os dados.
3. **Formato:** o enunciado pede `"veiculoId": 1` na entrada e um objeto `"veiculo": {...}` resumido na saída. Isso só é possível com DTOs diferentes.
4. **Nota:** o critério "DTOs e validação" vale 8 pontos e exige essa separação.

### Por que `record`?

Um `record` é uma classe curta, só para carregar dados: o Java cria sozinho construtor, getters, `equals` e `toString`. Os getters de record não têm o "get": é `dados.modelo()`, e não `dados.getModelo()`. Se preferir classes normais com getters/setters, também funciona.

### VeiculoRequest e VeiculoResponse

```java
package br.com.exemplo.frota.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record VeiculoRequest(

        @NotBlank(message = "O modelo é obrigatório")
        String modelo,

        @NotBlank(message = "A placa é obrigatória")
        String placa,

        @NotNull(message = "A capacidade é obrigatória")
        @Positive(message = "A capacidade deve ser maior que zero")
        Integer capacidade,

        @NotNull(message = "Informe se o veículo está ativo")
        Boolean ativo
) {
}
```

```java
package br.com.exemplo.frota.dto;

import br.com.exemplo.frota.entity.Veiculo;

public record VeiculoResponse(Long id, String modelo, String placa, Integer capacidade, Boolean ativo) {

    // Converte a entidade (banco) para o DTO (resposta)
    public static VeiculoResponse de(Veiculo v) {
        return new VeiculoResponse(v.getId(), v.getModelo(), v.getPlaca(), v.getCapacidade(), v.getAtivo());
    }
}
```

### AgendamentoRequest (entrada: o veículo vem só pelo id)

```java
package br.com.exemplo.frota.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record AgendamentoRequest(

        @NotBlank(message = "O nome do motorista é obrigatório")
        String motorista,

        @NotBlank(message = "O e-mail do motorista é obrigatório")
        @Email(message = "E-mail em formato inválido")
        String emailMotorista,

        @NotNull(message = "A quantidade de passageiros é obrigatória")
        @Positive(message = "A quantidade de passageiros deve ser maior que zero")
        Integer quantidadePassageiros,

        @NotNull(message = "A data e hora de início são obrigatórias")
        LocalDateTime dataHoraInicio,

        @NotNull(message = "A data e hora de término são obrigatórias")
        LocalDateTime dataHoraFim,

        @NotBlank(message = "O destino é obrigatório")
        String destino,

        @NotNull(message = "O veículo é obrigatório")
        Long veiculoId
) {
}
```

### AgendamentoResponse (saída: veículo resumido dentro)

```java
package br.com.exemplo.frota.dto;

import br.com.exemplo.frota.entity.Agendamento;
import br.com.exemplo.frota.entity.StatusAgendamento;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record AgendamentoResponse(
        Long id,
        String motorista,
        String emailMotorista,
        Integer quantidadePassageiros,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dataHoraInicio,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dataHoraFim,
        String destino,
        StatusAgendamento status,
        VeiculoResumo veiculo
) {

    public record VeiculoResumo(Long id, String modelo, String placa) {
    }

    public static AgendamentoResponse de(Agendamento a) {
        VeiculoResumo resumo = new VeiculoResumo(
                a.getVeiculo().getId(),
                a.getVeiculo().getModelo(),
                a.getVeiculo().getPlaca());

        return new AgendamentoResponse(
                a.getId(), a.getMotorista(), a.getEmailMotorista(),
                a.getQuantidadePassageiros(), a.getDataHoraInicio(), a.getDataHoraFim(),
                a.getDestino(), a.getStatus(), resumo);
    }
}
```

```java
package br.com.exemplo.frota.dto;

import br.com.exemplo.frota.entity.StatusAgendamento;

public record CancelamentoResponse(Long id, String motorista, StatusAgendamento status) {
}
```

O `@JsonFormat` garante que a data saia como `"2026-12-10T14:00:00"`. Sem ele, quando os segundos são zero, o Java escreve `"2026-12-10T14:00"`, diferente do exemplo do enunciado.

### As anotações de validação

| Anotação | Bloqueia | Use em |
| --- | --- | --- |
| `@NotBlank` | `null`, `""` e `"   "` (só espaços) | Textos (`String`) |
| `@NotNull` | Apenas `null` | Números, datas, booleanos, ids |
| `@Positive` | Zero e negativos | "Maior que zero" |
| `@Email` | Texto fora do formato de e-mail | E-mail (combine com `@NotBlank`, porque `@Email` aceita `null`) |

**Erro mais comum:** usar `@NotBlank` em `Integer` ou `LocalDateTime`. Dá erro na hora de validar, porque `@NotBlank` só funciona com texto.

As anotações sozinhas não fazem nada: quem dispara a validação é o `@Valid` no controller (Passo 9).

**"Início anterior ao término" não fica no DTO** porque compara dois campos, e as anotações simples olham um campo por vez. Essa regra vai para o service. (Dá para fazer uma anotação personalizada, mas é complexo demais para a prova.)

## Passo 7 — Exceções e tratamento de erros

A ideia é simples: quando o service encontra um problema, ele **lança uma exceção** (`throw`). Um "gerente" central, o `@RestControllerAdvice`, captura essa exceção e devolve ao cliente o código HTTP certo com uma mensagem. Sem esse gerente, qualquer exceção vira **500 Internal Server Error**, e o enunciado diz que situações previstas não podem dar erro interno.

### Três exceções próprias (uma por "tipo" de problema)

```java
package br.com.exemplo.frota.exception;

public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
```

Crie `RegraNegocioException` e `ConflitoException` do mesmo jeito, só trocando o nome. Elas estendem `RuntimeException` para não obrigar a escrever `throws` em todo método.

### O tratador central

```java
package br.com.exemplo.frota.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> naoEncontrado(RecursoNaoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<Map<String, String>> regraNegocio(RegraNegocioException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("erro", e.getMessage()));
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<Map<String, String>> conflito(ConflitoException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", e.getMessage()));
    }

    // Falhou @NotBlank, @Email, @Positive... -> lista campo por campo
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validacao(MethodArgumentNotValidException e) {
        Map<String, String> erros = new HashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(erro -> erros.put(erro.getField(), erro.getDefaultMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erros);
    }

    // JSON quebrado, data em formato errado, status inexistente no corpo
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erro", "Corpo da requisição inválido ou mal formatado"));
    }

    // /veiculos/abc ou ?status=XYZ
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erro", "Valor inválido para o parâmetro '" + e.getName() + "'"));
    }
}
```

Exemplo de resposta quando faltam campos:

```json
{
  "motorista": "O nome do motorista é obrigatório",
  "emailMotorista": "E-mail em formato inválido"
}
```

### Qual exceção para qual situação do enunciado

![Erros e códigos HTTP](imagens/07-erros-http.png)

| Situação | Quem detecta | Exceção | Código HTTP |
| --- | --- | --- | --- |
| Veículo não encontrado | Service | `RecursoNaoEncontradoException` | 404 Not Found |
| Agendamento não encontrado | Service | `RecursoNaoEncontradoException` | 404 Not Found |
| Veículo inativo | Service | `RegraNegocioException` | 400 Bad Request |
| Capacidade excedida | Service | `RegraNegocioException` | 400 Bad Request |
| Período inválido (início ≥ fim) | Service | `RegraNegocioException` | 400 Bad Request |
| Conflito de horário | Service + Repository | `ConflitoException` | 409 Conflict |
| Cancelar já cancelado | Service | `ConflitoException` | 409 Conflict |
| Cancelar concluído | Service | `ConflitoException` | 409 Conflict |
| Dados obrigatórios ausentes | `@Valid` no controller | `MethodArgumentNotValidException` | 400 Bad Request |
| Sem credenciais / credenciais erradas | Spring Security (automático) | — | 401 Unauthorized |

**Por que 409 para conflito?** 409 significa "o pedido está correto, mas choca com o estado atual do recurso". Horário já ocupado e reserva já cancelada são exatamente isso.

**Alternativa aceitável:** alguns professores preferem **422 Unprocessable Entity** para regras de negócio (inativo, capacidade): "entendi o JSON, mas o conteúdo não pode ser processado". 400 também é coerente. O importante é nunca devolver 200 ou 500 nesses casos e ser consistente.

**Veículo inexistente ao criar agendamento:** aqui usamos 404, porque o recurso referenciado não existe. Alguns preferem 400 ou 422 ("o corpo aponta para algo inválido"). As duas leituras são defensáveis.

## Passo 8 — Services: as regras de negócio

O **service** é o cérebro. É o critério que mais vale (20 pontos), então toda regra do enunciado precisa estar aqui, e não no controller. Ele recebe DTOs, usa repositories e entidades, aplica as regras e devolve DTOs.

![Fluxo de regras do service](imagens/08-fluxo-service.png)

### VeiculoService

```java
package br.com.exemplo.frota.service;

import br.com.exemplo.frota.dto.VeiculoRequest;
import br.com.exemplo.frota.dto.VeiculoResponse;
import br.com.exemplo.frota.entity.Veiculo;
import br.com.exemplo.frota.exception.RecursoNaoEncontradoException;
import br.com.exemplo.frota.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VeiculoService {

    private final VeiculoRepository repository;

    public VeiculoService(VeiculoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public VeiculoResponse criar(VeiculoRequest dados) {
        Veiculo veiculo = new Veiculo();
        veiculo.setModelo(dados.modelo());
        veiculo.setPlaca(dados.placa());
        veiculo.setCapacidade(dados.capacidade());
        veiculo.setAtivo(dados.ativo());

        Veiculo salvo = repository.save(veiculo);
        return VeiculoResponse.de(salvo);
    }

    public List<VeiculoResponse> listar() {
        return repository.findAll().stream().map(VeiculoResponse::de).toList();
    }

    public VeiculoResponse buscarPorId(Long id) {
        return VeiculoResponse.de(buscarEntidade(id));
    }

    // Público porque o AgendamentoService também usa
    public Veiculo buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado: id " + id));
    }
}
```

### AgendamentoService

```java
package br.com.exemplo.frota.service;

import br.com.exemplo.frota.dto.AgendamentoRequest;
import br.com.exemplo.frota.dto.AgendamentoResponse;
import br.com.exemplo.frota.dto.CancelamentoResponse;
import br.com.exemplo.frota.entity.Agendamento;
import br.com.exemplo.frota.entity.StatusAgendamento;
import br.com.exemplo.frota.entity.Veiculo;
import br.com.exemplo.frota.exception.ConflitoException;
import br.com.exemplo.frota.exception.RecursoNaoEncontradoException;
import br.com.exemplo.frota.exception.RegraNegocioException;
import br.com.exemplo.frota.repository.AgendamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;
    private final VeiculoService veiculoService;

    public AgendamentoService(AgendamentoRepository repository, VeiculoService veiculoService) {
        this.repository = repository;
        this.veiculoService = veiculoService;
    }

    @Transactional
    public AgendamentoResponse criar(AgendamentoRequest dados) {
        Veiculo veiculo = veiculoService.buscarEntidade(dados.veiculoId()); // 404 se não existir
        validarRegras(dados, veiculo, 0L);                                   // 0L = nada a ignorar

        Agendamento agendamento = new Agendamento();
        preencher(agendamento, dados, veiculo);
        agendamento.setStatus(StatusAgendamento.AGENDADO); // status inicial definido pelo sistema

        return AgendamentoResponse.de(repository.save(agendamento));
    }

    public List<AgendamentoResponse> listar(Long veiculoId, StatusAgendamento status) {
        List<Agendamento> lista;

        if (veiculoId != null && status != null) {
            lista = repository.findByVeiculoIdAndStatus(veiculoId, status);
        } else if (veiculoId != null) {
            lista = repository.findByVeiculoId(veiculoId);
        } else if (status != null) {
            lista = repository.findByStatus(status);
        } else {
            lista = repository.findAll();
        }

        return lista.stream().map(AgendamentoResponse::de).toList();
    }

    public AgendamentoResponse buscarPorId(Long id) {
        return AgendamentoResponse.de(buscarEntidade(id));
    }

    @Transactional
    public AgendamentoResponse atualizar(Long id, AgendamentoRequest dados) {
        Agendamento agendamento = buscarEntidade(id);                       // 404 agendamento
        Veiculo veiculo = veiculoService.buscarEntidade(dados.veiculoId()); // 404 veículo
        validarRegras(dados, veiculo, id); // ignora a si mesmo no conflito

        preencher(agendamento, dados, veiculo); // id e status NÃO mudam
        return AgendamentoResponse.de(repository.save(agendamento));
    }

    @Transactional
    public CancelamentoResponse cancelar(Long id) {
        Agendamento agendamento = buscarEntidade(id);

        if (agendamento.getStatus() == StatusAgendamento.CANCELADO) {
            throw new ConflitoException("Este agendamento já está cancelado");
        }
        if (agendamento.getStatus() == StatusAgendamento.CONCLUIDO) {
            throw new ConflitoException("Um agendamento concluído não pode ser cancelado");
        }

        agendamento.setStatus(StatusAgendamento.CANCELADO);
        repository.save(agendamento);

        return new CancelamentoResponse(agendamento.getId(), agendamento.getMotorista(), agendamento.getStatus());
    }

    private Agendamento buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado: id " + id));
    }

    private void validarRegras(AgendamentoRequest dados, Veiculo veiculo, Long idIgnorado) {
        if (!veiculo.getAtivo()) {
            throw new RegraNegocioException("O veículo está inativo e não aceita novos agendamentos");
        }
        if (dados.quantidadePassageiros() > veiculo.getCapacidade()) {
            throw new RegraNegocioException("Quantidade de passageiros (" + dados.quantidadePassageiros()
                    + ") excede a capacidade do veículo (" + veiculo.getCapacidade() + ")");
        }
        if (!dados.dataHoraInicio().isBefore(dados.dataHoraFim())) {
            throw new RegraNegocioException("A data/hora de início deve ser anterior à de término");
        }

        long conflitos = repository.contarConflitos(veiculo.getId(), StatusAgendamento.AGENDADO,
                dados.dataHoraInicio(), dados.dataHoraFim(), idIgnorado);

        if (conflitos > 0) {
            throw new ConflitoException("Já existe um agendamento para este veículo nesse horário");
        }
    }

    private void preencher(Agendamento agendamento, AgendamentoRequest dados, Veiculo veiculo) {
        agendamento.setMotorista(dados.motorista());
        agendamento.setEmailMotorista(dados.emailMotorista());
        agendamento.setQuantidadePassageiros(dados.quantidadePassageiros());
        agendamento.setDataHoraInicio(dados.dataHoraInicio());
        agendamento.setDataHoraFim(dados.dataHoraFim());
        agendamento.setDestino(dados.destino());
        agendamento.setVeiculo(veiculo);
    }
}
```

### Os conceitos usados

| Conceito | O que é | Exemplo |
| --- | --- | --- |
| `@Service` | Avisa ao Spring: "crie e gerencie esta classe" | Contratar o chef |
| Injeção pelo construtor | O Spring entrega o repository pronto no construtor. Você nunca escreve `new VeiculoRepository()` | O restaurante entrega as panelas ao chef |
| `@Transactional` | Tudo no método acontece junto ou nada acontece. Se der erro no meio, o banco volta como estava | Pagar e receber o produto: ou os dois, ou nenhum |
| `findById(id).orElseThrow(...)` | `findById` devolve um `Optional` (uma "caixa" que pode estar vazia). `orElseThrow` diz: "se estiver vazia, lance esta exceção" | Abrir o armário; se não tem nada, avisar o gerente |
| `.stream().map(X::de).toList()` | Pega cada entidade da lista e converte em DTO | Transformar cada ingrediente num prato |

### Por que as regras estão nesta ordem

1. **Existe?** Primeiro busca o veículo/agendamento: sem ele, nada mais faz sentido (404).
2. **Regras baratas:** ativo, capacidade e período só comparam valores já em mãos.
3. **Regra cara por último:** o conflito faz uma consulta no banco, então só roda se o resto passou.

### Por que o mesmo `validarRegras` serve para criar e atualizar

As regras são idênticas; a única diferença é quem ignorar no conflito. Na criação passa `0L` (ninguém tem id 0); na atualização passa o próprio `id`. Isso evita código repetido, o que conta em "organização e manutenção".

### Por que o controller não chama o repository direto?

Funcionaria, mas mistura responsabilidades: o garçom iria até a despensa. Se amanhã surgir uma regra nova (ex.: "agendamento só em dia útil"), ela entra em um único lugar, o service. Na correção, regra de negócio no controller perde pontos em "arquitetura".

## Passo 9 — Controllers, métodos HTTP e códigos de status

O **controller** é o garçom: define as rotas (URLs), recebe o pedido, chama o service e devolve a resposta. Ele não tem `if` de regra de negócio.

### Os métodos HTTP (os "verbos")

| Método | Significa | Exemplo do dia a dia | Sucesso |
| --- | --- | --- | --- |
| `GET` | Buscar / consultar | Olhar o cardápio | 200 OK |
| `POST` | Criar algo novo | Fazer um pedido novo | 201 Created |
| `PUT` | Substituir os dados inteiros de algo | Trocar o pedido inteiro | 200 OK |
| `PATCH` | Alterar só uma parte | "Só tira a cebola" | 200 OK |
| `DELETE` | Remover | Cancelar e jogar fora o pedido | 204 No Content |

### Rotas desta API

![Mapa de rotas](imagens/09-rotas.png)

| Operação | Método + rota | Sucesso | Erros possíveis |
| --- | --- | --- | --- |
| Verificar funcionamento | `GET /status` | 200 | — |
| Cadastrar veículo | `POST /veiculos` | 201 | 400, 401 |
| Listar veículos | `GET /veiculos` | 200 (ou `[]`) | 401 |
| Buscar veículo | `GET /veiculos/{id}` | 200 | 404, 401 |
| Cadastrar agendamento | `POST /agendamentos` | 201 | 400, 404, 409, 401 |
| Listar agendamentos | `GET /agendamentos?veiculoId=&status=` | 200 (ou `[]`) | 400, 401 |
| Buscar agendamento | `GET /agendamentos/{id}` | 200 | 404, 401 |
| Atualizar agendamento | `PUT /agendamentos/{id}` | 200 | 400, 404, 409, 401 |
| Cancelar agendamento | `PATCH /agendamentos/{id}/cancelamento` | 200 | 404, 409, 401 |

### Por que PATCH no cancelamento (e não DELETE ou PUT)?

- **DELETE** apagaria o registro. Cancelar não apaga: o agendamento continua existindo, só que com status `CANCELADO`, e o histórico fica.
- **PUT** significa "substituir o recurso inteiro", e o cancelamento não recebe corpo nenhum.
- **PATCH** significa "alterar parcialmente". Só o status muda. É o mais coerente.
- **POST** também aparece em algumas APIs, tratando `/cancelamento` como uma "ação". É defensável, mas PATCH é a escolha mais comum em aula.

### StatusController (rota pública)

```java
package br.com.exemplo.frota.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StatusController {

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("status", "online");
    }
}
```

### VeiculoController

```java
package br.com.exemplo.frota.controller;

import br.com.exemplo.frota.dto.VeiculoRequest;
import br.com.exemplo.frota.dto.VeiculoResponse;
import br.com.exemplo.frota.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/veiculos")
public class VeiculoController {

    private final VeiculoService service;

    public VeiculoController(VeiculoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VeiculoResponse criar(@RequestBody @Valid VeiculoRequest dados) {
        return service.criar(dados);
    }

    @GetMapping
    public List<VeiculoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public VeiculoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }
}
```

### AgendamentoController

```java
package br.com.exemplo.frota.controller;

import br.com.exemplo.frota.dto.AgendamentoRequest;
import br.com.exemplo.frota.dto.AgendamentoResponse;
import br.com.exemplo.frota.dto.CancelamentoResponse;
import br.com.exemplo.frota.entity.StatusAgendamento;
import br.com.exemplo.frota.service.AgendamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponse criar(@RequestBody @Valid AgendamentoRequest dados) {
        return service.criar(dados);
    }

    @GetMapping
    public List<AgendamentoResponse> listar(@RequestParam(required = false) Long veiculoId,
                                            @RequestParam(required = false) StatusAgendamento status) {
        return service.listar(veiculoId, status);
    }

    @GetMapping("/{id}")
    public AgendamentoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public AgendamentoResponse atualizar(@PathVariable Long id,
                                         @RequestBody @Valid AgendamentoRequest dados) {
        return service.atualizar(id, dados);
    }

    @PatchMapping("/{id}/cancelamento")
    public CancelamentoResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }
}
```

### Cada anotação

| Anotação | Tradução |
| --- | --- |
| `@RestController` | "Esta classe atende requisições e o retorno vira JSON" |
| `@RequestMapping("/veiculos")` | Prefixo de todas as rotas da classe |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping` | Qual verbo HTTP o método atende |
| `@RequestBody` | "Pegue o JSON do corpo e transforme neste DTO" |
| `@Valid` | "Antes de entrar, confira as anotações do DTO". **Sem ele, nenhuma validação funciona** |
| `@PathVariable` | Pega o valor da URL: em `/veiculos/5`, o `id` vale 5 |
| `@RequestParam(required = false)` | Pega o valor depois do `?`. `required = false` torna opcional (se não vier, chega `null`) |
| `@ResponseStatus(HttpStatus.CREATED)` | Troca o código de sucesso padrão (200) por 201 |

**Parâmetro de rota x de consulta:** `{id}` na rota identifica **um** recurso específico (`/agendamentos/3`). O `?veiculoId=1` é um **filtro** opcional sobre uma lista. Essa diferença é avaliada.

**`ResponseEntity` x `@ResponseStatus`:** as duas formas funcionam. Com `ResponseEntity.status(201).body(dto)` você controla tudo dentro do método; `@ResponseStatus` é mais curto. Use a que você praticou em aula.

O filtro `?status=AGENDADO` funciona direto com o enum: o Spring converte o texto no valor do enum. Se vier `?status=XYZ`, o tratador de erros (Passo 7) devolve 400.

## Passo 10 — Spring Security com HTTP Basic

**HTTP Basic** é a forma mais simples de login em API: em **toda** requisição, o cliente manda usuário e senha num cabeçalho (`Authorization: Basic ...`). Não tem tela de login nem token: é como mostrar o crachá cada vez que passa pela porta.

```java
package br.com.exemplo.frota.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 1) Regras de acesso
    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers("/status", "/error").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    // 2) Como a senha é codificada
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 3) O usuário exigido pelo enunciado
    @Bean
    public UserDetailsService usuarios(PasswordEncoder encoder) {
        UserDetails avaliador = User.withUsername("avaliador")
                .password(encoder.encode("senai123"))
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(avaliador);
    }
}
```

![Decisão do Spring Security](imagens/11-security.png)

### Linha por linha

| Trecho | O que faz | Se você esquecer... |
| --- | --- | --- |
| `@Configuration` + `@Bean` | Ensina o Spring a criar esses objetos e usar na aplicação | A configuração é ignorada; vale o padrão (usuário `user`, senha aleatória no console) |
| `csrf.disable()` | Desliga a proteção CSRF, feita para sites com formulário no navegador e cookie de sessão. API REST não usa isso | **POST, PUT e PATCH retornam 403 Forbidden**, mesmo com a senha certa. É o erro nº 1 de prova |
| `STATELESS` | Não guarda sessão: cada requisição se identifica sozinha | Funciona, mas após um login certo o servidor "lembra" de você por cookie, o que confunde testes de senha errada |
| `requestMatchers("/status", "/error").permitAll()` | Libera essas rotas sem senha | `/status` pede senha (perde ponto) |
| `anyRequest().authenticated()` | Todo o resto exige login | Rotas ficam abertas |
| `httpBasic(...)` | Ativa o login por HTTP Basic | Nenhuma forma de login funciona |
| `BCryptPasswordEncoder` | Transforma `senai123` num código embaralhado (hash), de mão única | Senha guardada "pura": o enunciado exige "mecanismo apropriado de codificação" |
| `InMemoryUserDetailsManager` | Guarda o usuário na memória (não precisa de tabela de usuários) | Sem o usuário `avaliador`, o corretor não consegue testar |
| `.roles("USER")` | Dá um perfil ao usuário. O enunciado não pede perfis, mas todo usuário precisa de pelo menos um | — |

### Por que liberar o `/error`?

Quando acontece um erro que o seu tratador não pegou, o Spring redireciona internamente para `/error` para montar a resposta. Se `/error` estiver protegido, um 400 ou 404 pode chegar ao cliente como **401**, escondendo o problema real. Liberar `/error` evita essa confusão.

### O que o cliente recebe

| Situação | Resposta |
| --- | --- |
| `/status` sem senha | 200 `{"status": "online"}` |
| `/veiculos` sem senha | 401 Unauthorized (automático) |
| `/veiculos` com senha errada | 401 Unauthorized (automático) |
| `/veiculos` com `avaliador` / `senai123` | Funciona normalmente |

**401 x 403:** 401 = "não sei quem você é" (sem login ou login errado). 403 = "sei quem você é, mas você não pode". Credenciais ausentes ou inválidas devem dar **401**. Se aparecer 403 num POST com a senha certa, é o CSRF ligado.

### Por que não usar JWT, tabela de usuários ou perfis?

O enunciado diz explicitamente que não é necessário. JWT exige gerar e validar tokens; tabela de usuários exige migration, entidade e cadastro. Tudo isso consome tempo de prova sem dar ponto. O usuário em memória atende 100% do pedido.

## Passo 11 — Testando no Postman ou Insomnia

Em todas as rotas (menos `/status`), configure a aba **Auth → Basic Auth** com usuário `avaliador` e senha `senai123`. Nas requisições com corpo, escolha **Body → raw → JSON**.

![Onde preencher no Postman/Insomnia](imagens/10-postman.png)

Siga esta ordem: cada teste prepara o próximo.

| # | Requisição | Corpo / detalhe | Esperado |
| --- | --- | --- | --- |
| 1 | `GET /status` sem Auth | — | 200 `{"status":"online"}` |
| 2 | `GET /veiculos` sem Auth | — | 401 |
| 3 | `GET /veiculos` com senha errada | — | 401 |
| 4 | `GET /veiculos` | Banco vazio | 200 `[]` |
| 5 | `POST /veiculos` | Van, capacidade 12, ativo `true` | 201, `id: 1` |
| 6 | `POST /veiculos` | Ônibus, capacidade 40, ativo `true` | 201, `id: 2` |
| 7 | `POST /veiculos` | Carro, capacidade 4, ativo `false` | 201, `id: 3` |
| 8 | `POST /veiculos` | `"modelo": ""` e `"capacidade": 0` | 400 com os dois erros |
| 9 | `GET /veiculos/99` | — | 404 |
| 10 | `POST /agendamentos` | Veículo 1, 10 passageiros, 14:00–16:00 | 201, status `AGENDADO` |
| 11 | `POST /agendamentos` | Veículo 1, 15:00–17:00 | 409 (conflito) |
| 12 | `POST /agendamentos` | Veículo 1, 16:00–18:00 | 201 (encosta, não conflita) |
| 13 | `POST /agendamentos` | Veículo 1, 20 passageiros | 400 (capacidade) |
| 14 | `POST /agendamentos` | Veículo 3 (inativo) | 400 (inativo) |
| 15 | `POST /agendamentos` | Início 16:00, fim 14:00 | 400 (período) |
| 16 | `POST /agendamentos` | `veiculoId: 99` | 404 |
| 17 | `POST /agendamentos` | `"emailMotorista": "abc"` | 400 (e-mail) |
| 18 | `GET /agendamentos?veiculoId=1&status=AGENDADO` | — | 200, só os do veículo 1 agendados |
| 19 | `PUT /agendamentos/1` | Mesmo horário, 8 passageiros | 200 (não conflita consigo mesmo) |
| 20 | `PUT /agendamentos/1` | Trocar para veículo 2 | 200, `veiculo.id: 2` |
| 21 | `PATCH /agendamentos/1/cancelamento` | Sem corpo | 200, status `CANCELADO` |
| 22 | `PATCH /agendamentos/1/cancelamento` | De novo | 409 (já cancelado) |
| 23 | `POST /agendamentos` | Veículo 2 no horário do cancelado | 201 (cancelado não bloqueia) |
| 24 | `PUT /agendamentos/99` | Corpo válido | 404 |

### Corpos prontos para copiar

Veículo:

```json
{
  "modelo": "Van Sprinter",
  "placa": "ABC1D23",
  "capacidade": 12,
  "ativo": true
}
```

Agendamento:

```json
{
  "motorista": "João Pereira",
  "emailMotorista": "joao.pereira@email.com",
  "quantidadePassageiros": 10,
  "dataHoraInicio": "2026-12-10T14:00:00",
  "dataHoraFim": "2026-12-10T16:00:00",
  "destino": "Visita técnica à fábrica",
  "veiculoId": 1
}
```

Resposta esperada do agendamento:

```json
{
  "id": 1,
  "motorista": "João Pereira",
  "emailMotorista": "joao.pereira@email.com",
  "quantidadePassageiros": 10,
  "dataHoraInicio": "2026-12-10T14:00:00",
  "dataHoraFim": "2026-12-10T16:00:00",
  "destino": "Visita técnica à fábrica",
  "status": "AGENDADO",
  "veiculo": {
    "id": 1,
    "modelo": "Van Sprinter",
    "placa": "ABC1D23"
  }
}
```

### Mesmos testes pelo terminal (curl)

```bash
curl http://localhost:8080/status

curl -u avaliador:senai123 http://localhost:8080/veiculos

curl -u avaliador:senai123 -X POST http://localhost:8080/veiculos \
  -H "Content-Type: application/json" \
  -d '{"modelo":"Van Sprinter","placa":"ABC1D23","capacidade":12,"ativo":true}'

curl -u avaliador:senai123 -X PATCH http://localhost:8080/agendamentos/1/cancelamento
```

O `-u usuario:senha` é o HTTP Basic do curl.

**Dica:** na prova, o enunciado do simulado não pede um endpoint para marcar `CONCLUIDO`. Para testar "cancelar concluído", altere direto no banco: `UPDATE agendamentos SET status = 'CONCLUIDO' WHERE id = 2;` e depois tente cancelar o id 2 (esperado: 409).

## O que não usar, erros comuns e checklist final

### O que NÃO usar (e por quê)

| Não use | Por quê | Use no lugar |
| --- | --- | --- |
| `ddl-auto=update` ou `create` | Proibido pelo enunciado; o banco tem que vir das migrations | `ddl-auto=none` + Flyway |
| Entidade como retorno do controller | Expõe a estrutura do banco e perde pontos em DTOs | Records de Response |
| Regra de negócio no controller | Quebra a separação de camadas | Tudo no service |
| `@OneToMany` bidirecional | Não é necessário e causa loop infinito no JSON | Só `@ManyToOne` no lado N |
| `DELETE` para cancelar | Cancelar muda status, não apaga | `PATCH /{id}/cancelamento` |
| JWT, cadastro de usuários, perfis | Enunciado diz que não precisa; gasta tempo | Usuário em memória + BCrypt |
| `NoOpPasswordEncoder` ou `{noop}senai123` | Senha sem codificação: perde ponto em segurança | `BCryptPasswordEncoder` |
| Buscar tudo e comparar conflito num `for` | Lento e não usa o banco como pedido | `@Query` com `COUNT` |
| Paginação, Swagger/OpenAPI | O enunciado dispensa | — |
| `try/catch` em todo controller | Repetitivo e bagunçado | Um `@RestControllerAdvice` central |

### Erros que travam a prova (e a solução)

| Sintoma | Causa provável | Solução |
| --- | --- | --- |
| `Unsupported Database: PostgreSQL` | Falta `flyway-database-postgresql` | Adicionar no `pom.xml` |
| `FATAL: database "frota_db" does not exist` | Banco não foi criado | `CREATE DATABASE frota_db;` |
| `password authentication failed` | Usuário/senha do PostgreSQL errados | Conferir `application.properties` |
| `Migration checksum mismatch` | Editou uma migration que já tinha rodado | Recriar o banco (no treino) ou criar V3 |
| Migration não roda | Nome errado (um `_` só, `v` minúsculo) ou pasta errada | `V1__nome.sql` em `db/migration` |
| `relation "veiculos" does not exist` | Migration não rodou ou `@Table` com nome diferente | Conferir nome da tabela nos dois lugares |
| `column ... does not exist` | Nome do atributo não bate com a coluna | `emailMotorista` ↔ `email_motorista` |
| `No property 'xyz' found` ao iniciar | Erro no nome de um método do repository | O nome deve usar os atributos da entidade |
| 403 em POST/PUT/PATCH | CSRF ligado | `.csrf(csrf -> csrf.disable())` |
| 401 em tudo, mesmo com senha certa | Senha sem `encoder.encode(...)` ou Auth não configurado no Postman | Conferir o `SecurityConfig` e a aba Auth |
| 404 em todas as rotas | Controllers fora do pacote da classe principal | Mover para subpacotes |
| Validação não funciona (salva vazio) | Esqueceu `@Valid` ou a dependência `validation` | Adicionar `@Valid` antes do `@RequestBody` |
| 500 ao enviar status no corpo/filtro inválido | Exceção não tratada | Handlers do Passo 7 |
| Status salvo como `0`, `1` | Faltou `@Enumerated(EnumType.STRING)` | Adicionar na entidade |

### Checklist final (rode antes de entregar)

- [ ] Apaguei e recriei o banco vazio, e a aplicação subiu sozinha
- [ ] As tabelas e a `flyway_schema_history` (com V1 e V2) aparecem no banco
- [ ] `GET /status` funciona sem senha
- [ ] As outras rotas dão 401 sem senha e com senha errada
- [ ] Cadastro de veículo devolve 201 com `id`
- [ ] Lista vazia devolve `[]`
- [ ] Busca de id inexistente devolve 404
- [ ] Agendamento válido devolve 201 com status `AGENDADO`
- [ ] Conflito devolve 409; horário encostado (16:00–18:00) é aceito
- [ ] Capacidade excedida, veículo inativo e período inválido devolvem 400
- [ ] Campos vazios e e-mail inválido devolvem 400 com mensagens
- [ ] Filtros `veiculoId`, `status` e os dois juntos funcionam
- [ ] PUT mantém `id` e `status`, e não conflita consigo mesmo
- [ ] Cancelamento muda para `CANCELADO`; cancelar de novo dá 409
- [ ] Agendamento cancelado não bloqueia novo agendamento no mesmo horário
- [ ] Nenhuma situação prevista devolve 500

### Se não der tempo de terminar

O enunciado pede para identificar o que ficou pronto. Priorize nesta ordem, porque cada item destrava pontos dos seguintes: (1) aplicação subindo com migrations; (2) cadastro e listagem de veículos; (3) cadastro de agendamento com as regras; (4) security; (5) filtros, atualização e cancelamento. Deixe um comentário ou um `README.md` dizendo o que funciona e o que faltou.
