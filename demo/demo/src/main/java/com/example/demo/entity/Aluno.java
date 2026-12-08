package com.example.demo.entity;

import jakarta.persistence.*;

/*
 * =====================================================================
 *  ENTIDADE ALUNO  ->  "espelho" da tabela aluno em Java
 * =====================================================================
 *  Cada OBJETO Aluno = uma LINHA da tabela aluno.
 *  Cada ATRIBUTO      = uma COLUNA.
 *
 *  É o lado "MUITOS" do relacionamento: MUITOS alunos pertencem a UMA turma.
 *
 *  Quem usa esta classe?
 *   - AlunoRepository: salva e busca objetos Aluno no banco.
 *   - AlunoService: cria/altera o Aluno a partir do DTO.
 *  Quem NÃO usa: o Controller. A entidade nunca sai da API; para fora
 *  vai sempre o AlunoResponseDTO.
 *
 *  A tabela é criada pelas migrations (V1, V2, V4), não pelo Java.
 *  O Hibernate só confere se esta classe bate com a tabela (ddl-auto=validate).
 * =====================================================================
 */
@Entity                 // diz ao JPA/Hibernate: "esta classe representa uma tabela"
@Table(name = "aluno")  // nome da tabela no banco
public class Aluno {

    @Id                                                   // chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // o BANCO gera o número (por isso a V2 criou o IDENTITY)
    private Long id;

    // @Column descreve a coluna: nullable=false -> NOT NULL; length=100 -> VARCHAR(100)
    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false)
    private Integer idade;

    // ---------------------------------------------------------------
    // RELACIONAMENTO  (a parte mais importante desta classe!)
    //
    // @ManyToOne = "MUITOS alunos para UMA turma".
    //   Lê-se a partir DESTA classe: Many (alunos) To One (turma).
    //
    // @JoinColumn(name = "turma_id") = a coluna da tabela aluno que guarda
    //   o id da turma (a chave estrangeira criada na V4).
    //
    // optional = false -> todo aluno PRECISA ter turma (turma_id NOT NULL).
    //
    // Na prática: no Java o aluno guarda o OBJETO Turma inteiro
    // (aluno.getTurma().getNome()), mas no banco só fica o NÚMERO (turma_id).
    // Quem faz essa tradução é o Hibernate:
    //   - ao SALVAR: pega aluno.getTurma().getId() e grava em turma_id
    //   - ao BUSCAR: lê turma_id e carrega a Turma junto
    // ---------------------------------------------------------------
    @ManyToOne(optional = false)
    @JoinColumn(name = "turma_id", nullable = false)
    private Turma turma;

    // ---------------------------------------------------------------
    // Getters e setters: o Hibernate usa para ler/escrever os valores,
    // e o Service usa para copiar os dados do DTO para cá.
    // A entidade precisa de um construtor vazio (o Java cria um
    // automaticamente quando não escrevemos nenhum).
    // ---------------------------------------------------------------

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

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
    }

    public Turma getTurma() {
        return turma;
    }

    public void setTurma(Turma turma) {
        this.turma = turma;
    }
}
