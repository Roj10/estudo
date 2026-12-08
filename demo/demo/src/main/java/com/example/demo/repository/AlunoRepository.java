package com.example.demo.repository;

import com.example.demo.entity.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/*
 * =====================================================================
 *  REPOSITORY DE ALUNO  ->  quem conversa com o banco
 * =====================================================================
 *  É só uma INTERFACE! Como funciona então?
 *  Ao estender JpaRepository<Aluno, Long>, o Spring Data JPA cria
 *  sozinho, ao iniciar a aplicação, uma classe que implementa tudo.
 *     <Aluno, Long> = "trabalho com a entidade Aluno, cujo id é Long"
 *
 *  Métodos que já vêm prontos (e o SQL que o Hibernate gera):
 *   save(aluno)      -> INSERT (se id == null) ou UPDATE (se já tem id)
 *   findAll()        -> SELECT * FROM aluno
 *   findById(id)     -> SELECT * FROM aluno WHERE id = ?   (devolve Optional)
 *   delete(aluno)    -> DELETE FROM aluno WHERE id = ?
 *   existsById(id), count()...
 *
 *  Quem chama: AlunoService e TurmaService. Controller NUNCA acessa repository.
 * =====================================================================
 */
public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    // Métodos pelo NOME, navegando no relacionamento:
    // "TurmaId" = atributo turma (do Aluno) -> atributo id (da Turma)
    //   findByTurmaId(5)   -> SELECT * FROM aluno WHERE turma_id = 5
    //   existsByTurmaId(5) -> existe algum aluno na turma 5?

    // Usado em GET /turmas/{id}/alunos
    List<Aluno> findByTurmaId(Long turmaId);

    // Usado na regra "não pode excluir turma que ainda tem alunos"
    boolean existsByTurmaId(Long turmaId);
}
