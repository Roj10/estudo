# API de Produtos (camadas, sem banco de dados)

API REST em Spring Boot organizada em camadas **Entity → Repository → Service → Controller**, com **DTOs**, **validação** e **tratamento de erros**.
**Não usa banco de dados**: os produtos ficam guardados na memória e somem quando a aplicação para.

## Como rodar

1. Abra a pasta `produtos-api` no IntelliJ (**File → Open** → selecione a pasta que tem o `pom.xml`).
2. Espere o Maven baixar as dependências (barra de progresso no canto inferior).
3. Abra `ProdutosApplication.java` e clique no ▶ ao lado do `main`.
4. Quando aparecer `Started ProdutosApplication`, a API está em `http://localhost:8080`.

Não precisa de PostgreSQL, pgAdmin nem arquivo de senha.

## Estrutura

```
src/main/java/com/example/produtos
├── ProdutosApplication.java  -> inicia a aplicação
├── entity/Produto.java       -> o modelo (id, nome, preco, quantidade)
├── repository/               -> guarda os dados (um Map na memória)
├── service/                  -> regras de negócio
├── controller/               -> rotas HTTP
├── dto/                      -> o que entra (Request, com validação) e o que sai (Response)
└── exception/                -> erros em JSON padronizado
```

## O caminho de uma requisição

```
Postman (JSON) -> Controller -> Service -> Repository (memória)
                     ▲            │
                     └── DTO ◄────┘
Erro em qualquer camada -> GlobalExceptionHandler -> JSON de erro
```

1. O **Controller** recebe o JSON, o Spring converte em `ProdutoRequestDTO` e o `@Valid` valida (inválido → 400).
2. O **Service** aplica as regras (nome repetido → 409; id inexistente → 404) e converte o DTO em `Produto`.
3. O **Repository** guarda ou busca no `Map` da memória e gera o id.
4. Na volta, o Service converte `Produto` → `ProdutoResponseDTO`, e o Controller devolve com o status certo.

## Onde fica o CRUD

| Operação | Rota | Controller / Service | Repository |
|---|---|---|---|
| **C**reate | `POST /produtos` | `salvar` | `save` |
| **R**ead (todos) | `GET /produtos` | `listar` | `findAll` |
| **R**ead (um) | `GET /produtos/{id}` | `buscarPorId` | `findById` |
| **U**pdate | `PUT /produtos/{id}` | `atualizar` | `save` |
| **D**elete | `DELETE /produtos/{id}` | `excluir` | `delete` |

## Validações e regras

| Campo | Regra |
|---|---|
| `nome` | obrigatório, até 100 caracteres, **não pode repetir** (409) |
| `preco` | obrigatório, maior que zero, até 2 casas decimais |
| `quantidade` | obrigatória, não pode ser negativa |

## Testando no Postman

Para cada requisição: escolha o método, digite a URL e, se tiver corpo, vá na aba **Body → raw → JSON**. Depois clique em **Send**.
Não precisa de login: esta API não tem segurança.

| # | Requisição | Body (JSON) | Esperado |
|---|---|---|---|
| 1 | `POST /produtos` | `{"nome":"Teclado","preco":150.90,"quantidade":10}` | **201** |
| 2 | `POST /produtos` | `{"nome":"Mouse","preco":50,"quantidade":5}` | **201** |
| 3 | `POST /produtos` | `{"nome":"teclado","preco":10,"quantidade":1}` | **409** nome repetido |
| 4 | `POST /produtos` | `{"nome":"","preco":0,"quantidade":-1}` | **400** com os 3 campos |
| 5 | `GET /produtos` | — | **200** lista |
| 6 | `GET /produtos/1` | — | **200** |
| 7 | `GET /produtos/99` | — | **404** |
| 8 | `GET /produtos/abc` | — | **400** |
| 9 | `PUT /produtos/1` | `{"nome":"Teclado Mecânico","preco":299.90,"quantidade":3}` | **200** |
| 10 | `PUT /produtos/1` | `{"nome":"Mouse","preco":10,"quantidade":1}` | **409** nome de outro produto |
| 11 | `DELETE /produtos/2` | — | **204** |
| 12 | `DELETE /produtos/2` | — | **404** já foi excluído |

Todas as URLs começam com `http://localhost:8080`.

> Como os dados ficam na memória, **reiniciar a aplicação apaga tudo** e os ids voltam a começar do 1.

## Exemplo de erro

```json
{
  "timestamp": "2026-12-08T13:00:00Z",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Um ou mais campos estão inválidos",
  "caminho": "/produtos",
  "campos": {
    "nome": "O nome é obrigatório",
    "preco": "O preço deve ser maior que zero",
    "quantidade": "A quantidade não pode ser negativa"
  }
}
```

## Para usar banco de dados depois

Só a camada **Repository** e a **Entity** mudam:
1. Adicione no `pom.xml` as dependências `spring-boot-starter-data-jpa` e `postgresql`.
2. Em `Produto`, coloque `@Entity`, `@Table`, `@Id` e `@GeneratedValue`.
3. Troque a classe `ProdutoRepository` por `public interface ProdutoRepository extends JpaRepository<Produto, Long>`. Os métodos `save`, `findAll`, `findById` e `delete` têm os mesmos nomes, então o **Service e o Controller não mudam**. Essa é a vantagem das camadas.
