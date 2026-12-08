package com.example.demo.controller;

import com.example.demo.dto.AlunoResponseDTO;
import com.example.demo.dto.TurmaRequestDTO;
import com.example.demo.dto.TurmaResponseDTO;
import com.example.demo.service.TurmaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/*
 * =====================================================================
 *  CONTROLLER DE TURMA  ->  porta de entrada HTTP das turmas
 * =====================================================================
 *  Mesma ideia do AlunoController: só HTTP; as regras ficam no TurmaService.
 *  (Veja as explicações detalhadas de @RequestBody, @PathVariable, @Valid
 *   e ResponseEntity no AlunoController.)
 *
 *  ENDPOINTS E QUEM PODE (regras no SecurityConfig):
 *   GET    /turmas              -> 200 lista             (PÚBLICO)
 *   GET    /turmas/{id}         -> 200 ou 404            (PÚBLICO)
 *   GET    /turmas/{id}/alunos  -> 200 lista ou 404      (PÚBLICO)
 *   POST   /turmas              -> 201, 400 ou 409       (ADMIN)
 *   PUT    /turmas/{id}         -> 200, 400, 404 ou 409  (ADMIN)
 *   DELETE /turmas/{id}         -> 204, 404 ou 409       (ADMIN)
 * =====================================================================
 */
@RestController
@RequestMapping("/turmas")
public class TurmaController {

    private final TurmaService service;

    public TurmaController(TurmaService service) {
        this.service = service;
    }

    // POST /turmas   Body: { "nome": "3A", "anoLetivo": 2026 }
    // -> 201 Created + header Location: /turmas/{id}
    @PostMapping
    public ResponseEntity<TurmaResponseDTO> salvar(@Valid @RequestBody TurmaRequestDTO dto) {
        TurmaResponseDTO criada = service.salvar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.getId())
                .toUri();
        return ResponseEntity.created(location).body(criada);
    }

    // GET /turmas -> lista todas
    @GetMapping
    public ResponseEntity<List<TurmaResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    // GET /turmas/1 -> id = 1 (vem da URL)
    @GetMapping("/{id}")
    public ResponseEntity<TurmaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // ---------------------------------------------------------------
    // GET /turmas/1/alunos -> todos os alunos da turma 1
    // ROTA ANINHADA: mostra o relacionamento na própria URL
    // ("os alunos QUE PERTENCEM à turma 1").
    // ---------------------------------------------------------------
    @GetMapping("/{id}/alunos")
    public ResponseEntity<List<AlunoResponseDTO>> listarAlunos(@PathVariable Long id) {
        return ResponseEntity.ok(service.listarAlunos(id));
    }

    // PUT /turmas/1   Body: { "nome": "3A", "anoLetivo": 2027 }
    @PutMapping("/{id}")
    public ResponseEntity<TurmaResponseDTO> atualizar(@PathVariable Long id,
                                                      @Valid @RequestBody TurmaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    // DELETE /turmas/1 -> 204 (ou 409 se ainda tiver alunos)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
