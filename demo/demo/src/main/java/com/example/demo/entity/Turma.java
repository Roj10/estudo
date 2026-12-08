package com.example.demo.entity;

import jakarta.persistence.*;

/*
 * =====================================================================
 *  ENTIDADE TURMA  ->  espelho da tabela turma (criada na V4)
 * =====================================================================
 *  É o lado "UM" do relacionamento:  UMA turma tem MUITOS alunos.
 *
 *  Repare que aqui NÃO existe uma lista de alunos (List<Aluno>).
 *  O relacionamento foi mapeado só do lado do Aluno (@ManyToOne), que é
 *  onde fica a chave estrangeira turma_id. Isso se chama relacionamento
 *  UNIDIRECIONAL: é mais simples e evita problemas (loop infinito no JSON,
 *  carregar todos os alunos sem precisar).
 *  Para listar os alunos de uma turma usamos AlunoRepository.findByTurmaId(id).
 *
 *  ADAPTANDO PARA OUTRO TEMA: Turma = o "pai" (Categoria, Autor, Cliente,
 *  Departamento...). Mesma estrutura: id + campos simples.
 * =====================================================================
 */
@Entity
@Table(name = "turma")
public class Turma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // banco gera (BIGSERIAL)
    private Long id;

    @Column(nullable = false, unique = true, length = 100) // unique -> uk_turma_nome na V4
    private String nome;

    // Atributo em camelCase (anoLetivo) -> coluna em snake_case (ano_letivo).
    // O Spring Boot faz essa conversão de nome sozinho.
    @Column(nullable = false)
    private Integer anoLetivo;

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

    public Integer getAnoLetivo() {
        return anoLetivo;
    }

    public void setAnoLetivo(Integer anoLetivo) {
        this.anoLetivo = anoLetivo;
    }
}
