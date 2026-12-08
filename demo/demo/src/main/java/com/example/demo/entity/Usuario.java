package com.example.demo.entity;

import jakarta.persistence.*;

/*
 * =====================================================================
 *  ENTIDADE USUARIO  ->  espelho da tabela usuario (criada na V3)
 * =====================================================================
 *  Representa quem pode fazer LOGIN na API.
 *
 *  Quem usa:
 *   - UsuarioService: cria usuário (cadastro) e troca perfil.
 *   - security/UsuarioDetailsService: busca o usuário pelo e-mail na hora do login.
 * =====================================================================
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // banco gera o id (BIGSERIAL na V3)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    // unique = true -> não pode repetir (no banco: CONSTRAINT uk_usuario_email)
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // Guarda o HASH BCrypt, NUNCA a senha em texto puro.
    // Ex.: senha "senha123" vira algo como "$2a$10$N9qo8uLOickgx2ZMRZoMye..."
    // Não dá para "desfazer" o hash; no login o BCrypt compara os dois.
    @Column(nullable = false, length = 100)
    private String senha;

    // @Enumerated(STRING): salva o NOME do enum ("ADMIN"/"USER") como texto.
    // (Sem isso, o JPA salvaria a posição: 0, 1 -> perigoso se mudar a ordem do enum)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Perfil perfil;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        this.perfil = perfil;
    }
}
