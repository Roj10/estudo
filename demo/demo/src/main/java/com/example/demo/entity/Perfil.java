package com.example.demo.entity;

/*
 * ENUM = uma lista FECHADA de valores possíveis.
 * Um usuário só pode ser ADMIN ou USER; qualquer outra coisa é erro.
 *
 * Onde é usado:
 *  - Usuario.perfil (salvo no banco como texto 'ADMIN'/'USER')
 *  - UsuarioDetailsService: vira ROLE_ADMIN / ROLE_USER para o Spring Security
 *  - SecurityConfig: hasRole("ADMIN") / hasAnyRole("USER","ADMIN")
 */
public enum Perfil {
    ADMIN, // pode tudo: excluir alunos, listar usuários, trocar perfis
    USER   // pode cadastrar e editar alunos
}
