package br.com.exemplo.frota.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// CONTROLLER = o "garçom": recebe a requisição HTTP e devolve a resposta.
// @RestController = "esta classe atende requisições e o retorno vira JSON".
@RestController
public class StatusController {

    // GET /status -> rota PÚBLICA (liberada no SecurityConfig) para saber se a API está no ar.
    @GetMapping("/status")
    public Map<String, String> status() {
        // Map.of("status", "online") vira o JSON { "status": "online" } com código 200.
        return Map.of("status", "online");
    }
}
