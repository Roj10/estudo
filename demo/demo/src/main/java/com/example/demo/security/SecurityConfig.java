package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/*
 * =====================================================================
 *  CONFIGURAÇÃO DE SEGURANÇA  ->  o "porteiro" da API
 * =====================================================================
 *  Toda requisição passa por aqui ANTES de chegar no controller.
 *
 *  COMO O LOGIN FUNCIONA (HTTP Basic):
 *   O cliente manda, em TODA requisição protegida, o header:
 *       Authorization: Basic bWFyaWFAZXNjb2xhLmNvbTpzZW5oYTEyMw==
 *   Isso é só "email:senha" codificado em Base64 (o Postman faz sozinho:
 *   aba Authorization -> Basic Auth). No curl: -u maria@escola.com:senha123
 *
 *  O QUE O SPRING FAZ COM ISSO:
 *   1) Decodifica o header e separa e-mail e senha
 *   2) Chama UsuarioDetailsService.loadUserByUsername(email) -> busca no banco
 *   3) Usa o PasswordEncoder (BCrypt, abaixo) para comparar a senha enviada
 *      com o hash salvo
 *   4) Se bater, verifica se o PERFIL pode acessar aquela rota (regras abaixo)
 *   5) Tudo ok -> segue para o controller. Senão -> 401 ou 403.
 *
 *  RESUMO DE QUEM PODE O QUÊ:
 *   PÚBLICO ....... POST /usuarios/registro, todos os GET de /alunos e /turmas
 *   USER ou ADMIN . POST, PUT, PATCH /alunos, GET /usuarios/me
 *   só ADMIN ...... DELETE /alunos/{id}, POST/PUT/DELETE /turmas,
 *                   GET /usuarios, PATCH /usuarios/{id}/perfil
 *
 *  401 Unauthorized = "não sei quem você é" (sem login ou senha errada)
 *  403 Forbidden    = "sei quem você é, mas você não pode fazer isso"
 * =====================================================================
 */
@Configuration      // classe de configuração: os métodos @Bean criam objetos que o Spring gerencia
@EnableWebSecurity  // liga a segurança web com as regras desta classe
public class SecurityConfig {

    // Quem monta o JSON de erro do 401/403 (classe ErroSegurancaHandler)
    private final ErroSegurancaHandler erroSegurancaHandler;

    public SecurityConfig(ErroSegurancaHandler erroSegurancaHandler) {
        this.erroSegurancaHandler = erroSegurancaHandler;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF é uma proteção para sites com cookie/sessão (formulários no navegador).
                // Nossa API não usa cookie (manda o login em cada requisição), então desligamos.
                // Se ficasse ligado, todo POST/PUT/PATCH/DELETE daria 403.
                .csrf(csrf -> csrf.disable())

                // STATELESS = o servidor não guarda sessão; cada requisição se identifica sozinha.
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // REGRAS DE ACESSO. São lidas DE CIMA PARA BAIXO: vale a PRIMEIRA que combinar.
                // Por isso as mais específicas vêm antes das mais gerais.
                .authorizeHttpRequests(auth -> auth
                        // ---- PÚBLICOS (sem login) ----
                        .requestMatchers(HttpMethod.POST, "/usuarios/registro").permitAll()
                        .requestMatchers(HttpMethod.GET, "/alunos", "/alunos/*").permitAll()
                        // /turmas/** = /turmas/1 e também /turmas/1/alunos
                        .requestMatchers(HttpMethod.GET, "/turmas", "/turmas/**").permitAll()
                        .requestMatchers("/error").permitAll() // página interna de erro do Spring

                        // ---- SÓ ADMIN ----
                        // hasRole("ADMIN") confere se o usuário tem ROLE_ADMIN
                        // (o UsuarioDetailsService transforma o Perfil ADMIN em ROLE_ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/alunos/*").hasRole("ADMIN")
                        // criar/editar/excluir turma (os GETs já foram liberados acima)
                        .requestMatchers("/turmas", "/turmas/**").hasRole("ADMIN")
                        // /usuarios/me vem ANTES da regra de /usuarios/** para não cair nela
                        .requestMatchers(HttpMethod.GET, "/usuarios/me").authenticated()
                        .requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN")

                        // ---- USER ou ADMIN (qualquer logado) ----
                        // sobra para /alunos: POST, PUT, PATCH
                        .requestMatchers("/alunos", "/alunos/**").hasAnyRole("USER", "ADMIN")

                        // ---- qualquer outra rota: precisa estar logado ----
                        .anyRequest().authenticated())

                // Liga o login HTTP Basic; se a senha estiver errada, quem responde é o nosso handler (401 em JSON)
                .httpBasic(basic -> basic.authenticationEntryPoint(erroSegurancaHandler))

                // Respostas de erro de segurança no nosso formato JSON:
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(erroSegurancaHandler) // 401: sem login
                        .accessDeniedHandler(erroSegurancaHandler));    // 403: sem permissão
        return http.build();
    }

    // ---------------------------------------------------------------
    // ARMAZENAMENTO SEGURO DE SENHA
    // @Bean = "Spring, guarde este objeto e entregue para quem pedir um PasswordEncoder".
    // Quem pede: UsuarioService (para gerar o hash no cadastro) e o próprio
    // Spring Security (para comparar a senha no login).
    // BCrypt: gera um hash lento de calcular (dificulta ataque de força bruta)
    // e com "sal" aleatório (a mesma senha gera hashes diferentes).
    // ---------------------------------------------------------------
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
