package com.example.demo.dto;

import com.example.demo.entity.Aluno;

/*
 * =====================================================================
 *  DTO DE SAÍDA (Response) - o que a API DEVOLVE sobre um aluno
 * =====================================================================
 *  DE ONDE VÊM OS DADOS?
 *   Da entidade Aluno que veio do banco (com a Turma carregada junto).
 *   O AlunoService chama AlunoResponseDTO.de(aluno) para converter.
 *
 *  PARA ONDE VAI?
 *   Service -> Controller -> o Spring (Jackson) chama os GETTERS
 *   e transforma em JSON:
 *       { "id": 1, "nome": "Ana", "idade": 17, "turmaId": 1, "turmaNome": "3A" }
 *   -> cada getter vira uma chave do JSON (getTurmaNome() -> "turmaNome").
 *
 *  Por que não devolver o objeto Turma inteiro dentro do aluno?
 *   Porque bastam o id e o nome; é mais simples para quem consome a API
 *   e não expõe a entidade.
 *
 *  Não tem setters: depois de criado, ninguém altera (só leitura).
 * =====================================================================
 */
public class AlunoResponseDTO {

    private Long id;
    private String nome;
    private Integer idade;
    private Long turmaId;
    private String turmaNome;

    public AlunoResponseDTO(Long id, String nome, Integer idade, Long turmaId, String turmaNome) {
        this.id = id;
        this.nome = nome;
        this.idade = idade;
        this.turmaId = turmaId;
        this.turmaNome = turmaNome;
    }

    // "Fábrica": converte a entidade em DTO num lugar só.
    // aluno.getTurma() = o objeto Turma que o Hibernate carregou pelo turma_id.
    // Uso: AlunoResponseDTO.de(aluno)   ou   .map(AlunoResponseDTO::de) numa lista.
    public static AlunoResponseDTO de(Aluno aluno) {
        return new AlunoResponseDTO(
                aluno.getId(),
                aluno.getNome(),
                aluno.getIdade(),
                aluno.getTurma().getId(),
                aluno.getTurma().getNome()
        );
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Integer getIdade() {
        return idade;
    }

    public Long getTurmaId() {
        return turmaId;
    }

    public String getTurmaNome() {
        return turmaNome;
    }
}
