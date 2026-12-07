package br.com.exemplo.frota.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

// SEGURANÇA = o "segurança da porta".
// @Configuration: esta classe tem configurações para o Spring.
// @EnableWebSecurity: liga a configuração personalizada do Spring Security.
// Cada método com @Bean cria um objeto que o Spring passa a usar na aplicação.
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // ---------- 1) REGRAS DE ACESSO: quem pode entrar onde ----------
    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http
                // Desliga o CSRF (proteção para sites com formulário e cookie de sessão).
                // API REST não usa isso. Se ficar ligado, POST/PUT/PATCH dão 403 mesmo com a senha certa.
                .csrf(csrf -> csrf.disable())

                // STATELESS: não guarda sessão; cada requisição precisa mandar usuário e senha.
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(regras -> regras
                        // Rotas PÚBLICAS: /status (pedido no enunciado) e /error
                        // (rota interna de erro do Spring; liberada para não esconder 400/404 como 401).
                        .requestMatchers("/status", "/error").permitAll()
                        // Qualquer outra rota EXIGE login. Sem login ou com senha errada -> 401.
                        .anyRequest().authenticated())

                // Ativa o login por HTTP Basic (usuário e senha no cabeçalho Authorization).
                .httpBasic(Customizer.withDefaults());

        return http.build();  // monta e devolve a configuração
    }

    // ---------- 2) CODIFICADOR DE SENHA ----------
    // BCrypt transforma a senha num "hash" (texto embaralhado, de mão única).
    // A senha nunca fica guardada "pura". No login, o Spring compara os hashes.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ---------- 3) USUÁRIO DA API ----------
    // Usuário exigido pelo enunciado, guardado na MEMÓRIA (não precisa de tabela no banco).
    // O Spring injeta o PasswordEncoder criado acima no parâmetro "encoder".
    @Bean
    public UserDetailsService usuarios(PasswordEncoder encoder) {
        UserDetails avaliador = User.withUsername("avaliador")   // nome de usuário
                .password(encoder.encode("senai123"))            // senha já codificada com BCrypt
                .roles("USER")                                   // perfil (todo usuário precisa de pelo menos um)
                .build();
        return new InMemoryUserDetailsManager(avaliador);        // "cadastro" em memória com esse usuário
    }
}
