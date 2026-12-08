package com.example.demo.dto;

import com.example.demo.entity.Turma;

/*
 * =====================================================================
 *  DTO DE SAÍDA DE TURMA
 * =====================================================================
 *  Vem da entidade Turma (convertida no TurmaService com .de(turma)) e
 *  vira JSON na resposta:
 *      { "id": 1, "nome": "3A", "anoLetivo": 2026 }
 * =====================================================================
 */
public class TurmaResponseDTO {

    private Long id;
    private String nome;
    private Integer anoLetivo;

    public TurmaResponseDTO(Long id, String nome, Integer anoLetivo) {
        this.id = id;
        this.nome = nome;
        this.anoLetivo = anoLetivo;
    }

    // Converte entidade -> DTO
    public static TurmaResponseDTO de(Turma turma) {
        return new TurmaResponseDTO(turma.getId(), turma.getNome(), turma.getAnoLetivo());
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Integer getAnoLetivo() {
        return anoLetivo;
    }
}
