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

// Controller dos agendamentos: define as rotas e repassa tudo para o AgendamentoService.
@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    // POST /agendamentos -> criar (201 Created).
    // Erros possíveis: 400 (dados/regras), 404 (veículo não existe), 409 (conflito).
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponse criar(@RequestBody @Valid AgendamentoRequest dados) {
        return service.criar(dados);
    }

    // GET /agendamentos -> listar, com filtros OPCIONAIS na URL:
    //   /agendamentos
    //   /agendamentos?veiculoId=1
    //   /agendamentos?status=AGENDADO
    //   /agendamentos?veiculoId=1&status=AGENDADO
    // @RequestParam pega o valor depois do "?". required = false = pode não vir (chega null).
    // O Spring converte o texto "AGENDADO" no valor do enum automaticamente.
    @GetMapping
    public List<AgendamentoResponse> listar(@RequestParam(required = false) Long veiculoId,
                                            @RequestParam(required = false) StatusAgendamento status) {
        return service.listar(veiculoId, status);
    }

    // GET /agendamentos/{id} -> buscar um (200 ou 404).
    @GetMapping("/{id}")
    public AgendamentoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    // PUT /agendamentos/{id} -> atualizar (200).
    // PUT = substituir os dados do recurso: o cliente manda o corpo completo.
    @PutMapping("/{id}")
    public AgendamentoResponse atualizar(@PathVariable Long id,
                                         @RequestBody @Valid AgendamentoRequest dados) {
        return service.atualizar(id, dados);
    }

    // PATCH /agendamentos/{id}/cancelamento -> cancelar (200).
    // PATCH = alteração PARCIAL: só o status muda, e não há corpo na requisição.
    // Não é DELETE porque o registro não é apagado; ele continua existindo como CANCELADO.
    @PatchMapping("/{id}/cancelamento")
    public CancelamentoResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }
}
