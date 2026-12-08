package com.example.demo.controller;

import com.example.demo.dto.AlunoPatchDTO;
import com.example.demo.dto.AlunoRequestDTO;
import com.example.demo.dto.AlunoResponseDTO;
import com.example.demo.service.AlunoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/*
 * =====================================================================
 *  CONTROLLER DE ALUNO  ->  a "porta de entrada" HTTP da API
 * =====================================================================
 *  RESPONSABILIDADE: só a comunicação HTTP.
 *   - recebe a requisição (URL, método, JSON)
 *   - entrega os dados para o AlunoService
 *   - devolve a resposta com o STATUS HTTP certo
 *  NÃO tem regra de negócio e NÃO acessa o banco.
 *
 *  ANTES DE CHEGAR AQUI a requisição já passou pelo SecurityConfig
 *  (login/perfil). Se não tinha permissão, nem chega neste código.
 *
 *  DE ONDE VÊM OS DADOS DE CADA MÉTODO?
 *   @RequestBody -> do CORPO da requisição (o JSON). O Spring converte
 *                   o JSON no objeto DTO automaticamente.
 *   @PathVariable -> de um pedaço da URL. Em /alunos/5, o {id} vale 5.
 *   @Valid        -> manda validar o DTO (@NotBlank, @Min...) ANTES de
 *                   entrar no método. Se falhar, o método nem roda: vai
 *                   direto para o GlobalExceptionHandler -> 400.
 *
 *  ResponseEntity<T> = a resposta completa: status + headers + corpo (T).
 *
 *  RESUMO DOS ENDPOINTS:
 *   POST   /alunos       -> 201 Created  (+ header Location)
 *   GET    /alunos       -> 200 OK (lista)
 *   GET    /alunos/{id}  -> 200 OK  ou 404
 *   PUT    /alunos/{id}  -> 200 OK  ou 400/404
 *   PATCH  /alunos/{id}  -> 200 OK  ou 400/404
 *   DELETE /alunos/{id}  -> 204 No Content  ou 404 (só ADMIN, senão 403)
 * =====================================================================
 */
@RestController            // = @Controller + @ResponseBody: tudo que os métodos retornam vira JSON
@RequestMapping("/alunos") // prefixo de TODAS as rotas desta classe
public class AlunoController {

    private final AlunoService service;

    // Injeção de dependência: o Spring entrega o AlunoService pronto.
    public AlunoController(AlunoService service) {
        this.service = service;
    }

    // ---------------------------------------------------------------
    // POST /alunos  -> cadastrar
    // Exemplo de requisição:
    //   POST http://localhost:8080/alunos
    //   Authorization: Basic (e-mail:senha)       <- precisa estar logado (USER ou ADMIN)
    //   Body: { "nome": "Ana", "idade": 17, "turmaId": 1 }
    //
    // Caminho: JSON -> AlunoRequestDTO (@RequestBody) -> validação (@Valid)
    //          -> service.salvar (busca a turma 1; se não existir -> 404)
    //          -> volta AlunoResponseDTO com id e o nome da turma
    //          -> 201 Created + Location: http://localhost:8080/alunos/1
    // ---------------------------------------------------------------
    @PostMapping
    public ResponseEntity<AlunoResponseDTO> salvar(@Valid @RequestBody AlunoRequestDTO dto) {
        AlunoResponseDTO criado = service.salvar(dto);

        // Monta a URL do recurso criado: pega a URL atual (/alunos) e acrescenta /{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.getId())
                .toUri();

        // 201 Created = "criei um recurso novo". O padrão REST manda devolver
        // onde ele está (header Location) e o próprio recurso no corpo.
        return ResponseEntity.created(location).body(criado);
    }

    // ---------------------------------------------------------------
    // GET /alunos  -> listar todos (PÚBLICO: não precisa de login)
    // Não recebe nada; devolve a lista em JSON: [ {...}, {...} ]
    // ---------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<AlunoResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar()); // ok(...) = status 200 + corpo
    }

    // ---------------------------------------------------------------
    // GET /alunos/{id}  -> buscar um (PÚBLICO)
    // GET /alunos/5 -> id = 5 (vem da URL pelo @PathVariable)
    // Se não existir, o service lança exceção -> 404 (este método não precisa tratar)
    // Se mandar /alunos/abc -> não converte para Long -> 400
    // ---------------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<AlunoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // ---------------------------------------------------------------
    // PUT /alunos/{id}  -> atualizar TUDO
    // Recebe DOIS dados: o id (da URL) e o aluno completo (do corpo JSON)
    // Body: { "nome": "Ana Souza", "idade": 18, "turmaId": 2 }  (todos obrigatórios)
    // ---------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<AlunoResponseDTO> atualizar(@PathVariable Long id,
                                                      @Valid @RequestBody AlunoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    // ---------------------------------------------------------------
    // PATCH /alunos/{id}  -> atualizar SÓ ALGUNS campos
    // Body: { "turmaId": 2 }   -> troca o aluno de turma (usa AlunoPatchDTO, onde tudo é opcional)
    // ---------------------------------------------------------------
    @PatchMapping("/{id}")
    public ResponseEntity<AlunoResponseDTO> atualizarParcial(@PathVariable Long id,
                                                             @Valid @RequestBody AlunoPatchDTO dto) {
        return ResponseEntity.ok(service.atualizarParcial(id, dto));
    }

    // ---------------------------------------------------------------
    // DELETE /alunos/{id}  -> excluir (SÓ ADMIN; regra no SecurityConfig)
    // 204 No Content = "deu certo e não tenho nada para devolver no corpo"
    // ResponseEntity<Void> = resposta sem corpo
    // ---------------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
