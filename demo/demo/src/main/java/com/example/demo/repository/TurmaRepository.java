package com.example.demo.repository;

import com.example.demo.entity.Turma;
import org.springframework.data.jpa.repository.JpaRepository;

/*
 * =====================================================================
 *  REPOSITORY DE TURMA
 * =====================================================================
 *  Herdando JpaRepository<Turma, Long> já ganhamos save, findAll,
 *  findById, delete... (veja a explicação no AlunoRepository).
 *
 *  Métodos criados pelo NOME (o Spring gera o SQL):
 *   existsByNomeIgnoreCase(nome)
 *     -> "existe turma com este nome, ignorando maiúsc./minúsc.?"
 *     -> usado no CADASTRO para não repetir nome ("3A" e "3a" = mesma turma)
 *
 *   existsByNomeIgnoreCaseAndIdNot(nome, id)
 *     -> "existe OUTRA turma (id diferente) com este nome?"
 *     -> usado na ATUALIZAÇÃO: a própria turma pode manter o nome dela
 *
 *  Palavras que o Spring entende no nome: And, Or, Not, IgnoreCase,
 *  Containing, GreaterThan, LessThan, OrderBy...
 * =====================================================================
 */
public interface TurmaRepository extends JpaRepository<Turma, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
