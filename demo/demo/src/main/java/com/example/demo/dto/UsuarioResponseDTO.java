package com.example.demo.dto;

import com.example.demo.entity.Perfil;
import com.example.demo.entity.Usuario;

/*
 * =====================================================================
 *  DTO DE SAÍDA DE USUÁRIO
 * =====================================================================
 *  Vem da entidade Usuario (convertida pelo UsuarioService com .de(usuario))
 *  e vira JSON na resposta:
 *      { "id": 2, "nome": "Maria", "email": "maria@escola.com", "perfil": "USER" }
 *
 *  O MAIS IMPORTANTE: não tem o campo "senha".
 *  Se devolvêssemos a entidade direto, o hash da senha iria junto na
 *  resposta. Esse é um dos principais motivos de usar DTO.
 * =====================================================================
 */
public class UsuarioResponseDTO {

    private Long id;
    private String nome;
    private String email;
    private Perfil perfil;

    public UsuarioResponseDTO(Long id, String nome, String email, Perfil perfil) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
    }

    // Converte entidade -> DTO (repare que a senha é deixada de fora)
    public static UsuarioResponseDTO de(Usuario usuario) {
        return new UsuarioResponseDTO(usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPerfil());
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public Perfil getPerfil() {
        return perfil;
    }
}
