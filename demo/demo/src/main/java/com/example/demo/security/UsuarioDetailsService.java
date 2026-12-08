package com.example.demo.security;

import com.example.demo.entity.Usuario;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.UsuarioService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/*
 * =====================================================================
 *  PONTE ENTRE O SPRING SECURITY E A NOSSA TABELA usuario
 * =====================================================================
 *  O Spring Security não sabe onde estão os usuários. Ele só sabe que,
 *  na hora do login, deve chamar um "UserDetailsService".
 *  Esta classe implementa essa interface ensinando: "busque na tabela
 *  usuario pelo e-mail".
 *
 *  QUEM CHAMA: o próprio Spring Security, durante o login HTTP Basic.
 *  O "username" que ele passa é o que veio no header Authorization
 *  (no nosso caso, o e-mail).
 *
 *  Por ser um @Service que implementa UserDetailsService, o Spring Boot
 *  detecta sozinho e usa esta classe (e deixa de criar aquele usuário
 *  "user" com senha aleatória no console).
 * =====================================================================
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository repository;

    public UsuarioDetailsService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 1) Busca no banco. Se não achar -> o Spring responde 401 (login inválido).
        Usuario usuario = repository.findByEmail(UsuarioService.normalizarEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        // 2) Converte o nosso Usuario no formato que o Spring Security entende (UserDetails).
        //    Depois disto, o Spring compara a senha digitada com o hash usando o BCrypt.
        return User.withUsername(usuario.getEmail())
                .password(usuario.getSenha())        // o HASH que está no banco
                .roles(usuario.getPerfil().name())   // "ADMIN" vira ROLE_ADMIN; "USER" vira ROLE_USER
                .build();
    }
}
