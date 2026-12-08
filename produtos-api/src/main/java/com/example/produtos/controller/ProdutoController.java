package com.example.produtos.controller;

import com.example.produtos.dto.ProdutoRequestDTO;
import com.example.produtos.dto.ProdutoResponseDTO;
import com.example.produtos.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/*
 * =====================================================================
 *  CONTROLLER (apresentação)  ->  a porta de entrada HTTP
 * =====================================================================
 *  Só cuida do HTTP: recebe a requisição, chama o Service e devolve
 *  o status certo. NÃO tem regra de negócio.
 *
 *  DE ONDE VÊM OS DADOS:
 *   @RequestBody  -> do corpo JSON (vira ProdutoRequestDTO)
 *   @PathVariable -> de um pedaço da URL (/produtos/5 -> id = 5)
 *   @Valid        -> valida o DTO ANTES de entrar no método (falhou -> 400)
 *
 *   POST   /produtos       -> 201 Created (+ header Location)
 *   GET    /produtos       -> 200 OK
 *   GET    /produtos/{id}  -> 200 OK ou 404
 *   PUT    /produtos/{id}  -> 200 OK, 400, 404 ou 409
 *   DELETE /produtos/{id}  -> 204 No Content ou 404
 * =====================================================================
 */
@RestController             // tudo que os métodos retornam vira JSON
@RequestMapping("/produtos") // prefixo de todas as rotas desta classe
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> salvar(@Valid @RequestBody ProdutoRequestDTO dto) {
        ProdutoResponseDTO criado = service.salvar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.getId())
                .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<ProdutoResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> atualizar(@PathVariable Long id,
                                                        @Valid @RequestBody ProdutoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
