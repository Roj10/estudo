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

// Controller dos veículos. Só recebe e repassa: NÃO tem regra de negócio
// (as regras ficam no service).
@RestController
@RequestMapping("/veiculos")  // prefixo de todas as rotas desta classe
public class VeiculoController {

    private final VeiculoService service;

    // Injeção de dependência: o Spring entrega o service pronto.
    public VeiculoController(VeiculoService service) {
        this.service = service;
    }

    // POST /veiculos -> cadastrar.
    // @RequestBody: pega o JSON do corpo e transforma em VeiculoRequest.
    // @Valid: confere as validações do DTO ANTES de entrar no método (se falhar, 400).
    // @ResponseStatus(CREATED): troca o código de sucesso de 200 para 201 Created.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VeiculoResponse criar(@RequestBody @Valid VeiculoRequest dados) {
        return service.criar(dados);
    }

    // GET /veiculos -> listar todos (200; lista vazia [] se não houver nenhum).
    @GetMapping
    public List<VeiculoResponse> listar() {
        return service.listar();
    }

    // GET /veiculos/{id} -> buscar um (200, ou 404 se não existir).
    // @PathVariable: pega o número da URL. Em /veiculos/5, id = 5.
    @GetMapping("/{id}")
    public VeiculoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }
}
