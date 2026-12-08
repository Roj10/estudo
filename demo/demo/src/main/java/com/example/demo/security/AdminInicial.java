package com.example.demo.security;

import com.example.demo.entity.Perfil;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/*
 * =====================================================================
 *  CRIA O PRIMEIRO ADMIN AO INICIAR A APLICAÇÃO
 * =====================================================================
 *  PROBLEMA: o cadastro público só cria USER, e só um ADMIN pode
 *  promover alguém. Então quem é o primeiro ADMIN?
 *
 *  SOLUÇÃO: esta classe roda UMA vez sempre que a aplicação sobe
 *  (CommandLineRunner = "rode o método run() depois de iniciar").
 *  Ela lê e-mail e senha da configuração e cria o ADMIN se ainda não existir.
 *
 *  DE ONDE VÊM OS DADOS?
 *   @Value("${app.admin.email:}") lê a chave app.admin.email do
 *   application.properties (que por sua vez lê do application-local.properties
 *   ou da variável de ambiente ADMIN_EMAIL). O ":" no fim = "vazio se não existir".
 *
 *  Por que não colocar o admin numa migration com INSERT?
 *   Porque a senha (ou o hash dela) ficaria publicada no GitHub. Assim, não fica.
 * =====================================================================
 */
@Component
public class AdminInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);

    private final UsuarioRepository repository;
    private final UsuarioService usuarioService;
    private final String email;
    private final String senha;

    public AdminInicial(UsuarioRepository repository,
                        UsuarioService usuarioService,
                        @Value("${app.admin.email:}") String email,
                        @Value("${app.admin.senha:}") String senha) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        // Não configurou? Só avisa no console e não cria nada.
        if (email.isBlank() || senha.isBlank()) {
            log.warn("app.admin.email/app.admin.senha não configurados: nenhum ADMIN inicial foi criado.");
            return;
        }
        // Já existe (subiu a aplicação de novo)? Não faz nada.
        if (repository.existsByEmail(UsuarioService.normalizarEmail(email))) {
            return;
        }
        // Reaproveita a regra do UsuarioService (normaliza e-mail + gera hash BCrypt)
        usuarioService.criar("Administrador", email, senha, Perfil.ADMIN);
        log.info("Usuário ADMIN inicial criado: {}", email);
    }
}
