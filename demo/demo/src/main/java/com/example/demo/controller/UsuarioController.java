package com.example.demo.controller;

import com.example.demo.dto.PerfilRequestDTO;
import com.example.demo.dto.UsuarioRequestDTO;
import com.example.demo.dto.UsuarioResponseDTO;
import com.example.demo.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * =====================================================================
 *  CONTROLLER DE USUÁRIO  ->  rotas de conta e perfis
 * =====================================================================
 *  Quem pode acessar cada rota está definido no security/SecurityConfig:
 *   POST  /usuarios/registro      -> PÚBLICO (qualquer um cria conta)
 *   GET   /usuarios/me            -> qualquer usuário LOGADO
 *   GET   /usuarios               -> só ADMIN
 *   PATCH /usuarios/{id}/perfil   -> só ADMIN
 *
 *  Igual ao AlunoController: só HTTP, e as regras ficam no UsuarioService.
 * =====================================================================
 */
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // ---------------------------------------------------------------
    // POST /usuarios/registro  (PÚBLICO)
    // Body: { "nome": "Maria", "email": "maria@escola.com", "senha": "senha123" }
    // Resposta: 201 + { "id": 2, "nome": "Maria", "email": "...", "perfil": "USER" }
    // E-mail repetido -> 409 (o service lança RegraNegocioException)
    // ---------------------------------------------------------------
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponseDTO> registrar(@Valid @RequestBody UsuarioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(dto));
    }

    // ---------------------------------------------------------------
    // GET /usuarios/me  -> "quem sou eu?"
    // DE ONDE VEM O DADO? Não vem do JSON nem da URL!
    // O Spring Security já conferiu o login e coloca aqui o objeto
    // Authentication. authentication.getName() = o e-mail de quem logou.
    // ---------------------------------------------------------------
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> me(Authentication authentication) {
        return ResponseEntity.ok(service.buscarPorEmail(authentication.getName()));
    }

    // GET /usuarios  (só ADMIN) -> lista todos os usuários (sem senha)
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    // ---------------------------------------------------------------
    // PATCH /usuarios/{id}/perfil  (só ADMIN)
    // id vem da URL; o novo perfil vem do corpo: { "perfil": "ADMIN" }
    // ---------------------------------------------------------------
    @PatchMapping("/{id}/perfil")
    public ResponseEntity<UsuarioResponseDTO> alterarPerfil(@PathVariable Long id,
                                                            @Valid @RequestBody PerfilRequestDTO dto) {
        return ResponseEntity.ok(service.alterarPerfil(id, dto.getPerfil()));
    }
}
