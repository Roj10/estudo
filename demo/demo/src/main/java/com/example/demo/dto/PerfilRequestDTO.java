package com.example.demo.dto;

import com.example.demo.entity.Perfil;
import jakarta.validation.constraints.NotNull;

/*
 * =====================================================================
 *  DTO PARA TROCAR O PERFIL - PATCH /usuarios/{id}/perfil  (só ADMIN)
 * =====================================================================
 *  DE ONDE VEM: corpo JSON, ex.:  { "perfil": "ADMIN" }
 *  O Jackson converte o texto "ADMIN" no enum Perfil.ADMIN.
 *
 *  E se vier { "perfil": "CHEFE" }?
 *   O Jackson não consegue converter (não existe no enum) e lança
 *   HttpMessageNotReadableException -> GlobalExceptionHandler -> HTTP 400.
 *  E se vier { } ?
 *   perfil fica null -> @NotNull falha -> HTTP 400 com a mensagem abaixo.
 * =====================================================================
 */
public class PerfilRequestDTO {

    @NotNull(message = "O perfil é obrigatório (ADMIN ou USER)")
    private Perfil perfil;

    public Perfil getPerfil() {
        return perfil;
    }

    public void setPerfil(Perfil perfil) {
        this.perfil = perfil;
    }
}
