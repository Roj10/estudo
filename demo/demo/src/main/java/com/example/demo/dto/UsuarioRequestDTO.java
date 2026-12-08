package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
 * =====================================================================
 *  DTO DE ENTRADA DO CADASTRO DE USUÁRIO - POST /usuarios/registro
 * =====================================================================
 *  DE ONDE VEM: corpo JSON da requisição, ex.:
 *      { "nome": "Maria", "email": "maria@escola.com", "senha": "senha123" }
 *
 *  PARA ONDE VAI: UsuarioController -> UsuarioService.registrar(dto)
 *                 -> a senha é transformada em hash BCrypt antes de salvar.
 *
 *  Repare: NÃO existe campo "perfil" aqui. Assim ninguém consegue se
 *  cadastrar como ADMIN mandando "perfil":"ADMIN" no JSON (segurança!).
 *  Todo cadastro público vira USER.
 * =====================================================================
 */
public class UsuarioRequestDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    // @Email: confere se tem formato de e-mail (algo@algo)
    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "E-mail inválido")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
    private String email;

    // mínimo 6 caracteres; máximo 72 porque o BCrypt só usa os 72 primeiros bytes
    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres")
    private String senha;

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
}
