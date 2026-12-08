package com.example.demo.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

/*
 * =====================================================================
 *  RESPOSTAS DE ERRO DA SEGURANÇA (401 e 403)
 * =====================================================================
 *  Por que não usar o GlobalExceptionHandler?
 *  Porque o Spring Security barra a requisição ANTES de chegar no
 *  controller, e o GlobalExceptionHandler só pega erros de controllers.
 *  Então precisamos escrever a resposta aqui, "na mão", no mesmo
 *  formato JSON do ErroResponse (requisito: respostas padronizadas).
 *
 *  Implementa duas interfaces do Spring Security:
 *   AuthenticationEntryPoint -> chamado quando NÃO está autenticado (401)
 *   AccessDeniedHandler      -> chamado quando está autenticado mas SEM permissão (403)
 *
 *  Quem registra esta classe: SecurityConfig (.httpBasic e .exceptionHandling)
 * =====================================================================
 */
@Component // cria um objeto desta classe para o Spring injetar no SecurityConfig
public class ErroSegurancaHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    // 401 - sem login, ou e-mail/senha errados.
    // Ex.: POST /alunos sem o header Authorization.
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        // Header padrão do HTTP Basic: avisa o cliente que ele precisa mandar login
        response.setHeader("WWW-Authenticate", "Basic realm=\"demo\"");
        escrever(response, 401, "Unauthorized",
                "Autenticação necessária: credenciais ausentes ou inválidas", request.getRequestURI());
    }

    // 403 - logado, mas o perfil não pode.
    // Ex.: usuário USER tentando DELETE /alunos/1 (só ADMIN pode).
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        escrever(response, 403, "Forbidden",
                "Seu perfil não tem permissão para esta operação", request.getRequestURI());
    }

    // Escreve o JSON direto na resposta HTTP
    private void escrever(HttpServletResponse response, int status, String erro,
                          String mensagem, String caminho) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8"); // para os acentos saírem certos
        String json = "{"
                + "\"timestamp\":\"" + Instant.now() + "\","
                + "\"status\":" + status + ","
                + "\"erro\":\"" + erro + "\","
                + "\"mensagem\":\"" + mensagem + "\","
                + "\"caminho\":\"" + caminho.replace("\"", "") + "\","
                + "\"campos\":null"
                + "}";
        response.getWriter().write(json);
    }
}
