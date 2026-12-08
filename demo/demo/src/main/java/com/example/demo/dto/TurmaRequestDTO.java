package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
 * =====================================================================
 *  DTO DE ENTRADA DE TURMA - POST e PUT /turmas
 * =====================================================================
 *  DE ONDE VEM: corpo JSON da requisição, ex.:
 *      { "nome": "3A", "anoLetivo": 2026 }
 *  O Jackson chama setNome("3A") e setAnoLetivo(2026).
 *
 *  PARA ONDE VAI: TurmaController -> TurmaService -> entidade Turma -> banco.
 *  Validação acontece por causa do @Valid no controller (falhou -> 400).
 * =====================================================================
 */
public class TurmaRequestDTO {

    @NotBlank(message = "O nome da turma é obrigatório")
    @Size(max = 100, message = "O nome da turma deve ter no máximo 100 caracteres")
    private String nome;

    @NotNull(message = "O ano letivo é obrigatório")
    @Min(value = 2000, message = "O ano letivo deve ser a partir de 2000")
    @Max(value = 2100, message = "O ano letivo deve ser até 2100")
    private Integer anoLetivo;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getAnoLetivo() {
        return anoLetivo;
    }

    public void setAnoLetivo(Integer anoLetivo) {
        this.anoLetivo = anoLetivo;
    }
}
