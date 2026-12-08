package com.example.demo.service;

import com.example.demo.dto.AlunoResponseDTO;
import com.example.demo.dto.TurmaRequestDTO;
import com.example.demo.dto.TurmaResponseDTO;
import com.example.demo.entity.Turma;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.exception.RegraNegocioException;
import com.example.demo.repository.AlunoRepository;
import com.example.demo.repository.TurmaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * =====================================================================
 *  SERVICE DE TURMA  ->  regras de negócio das turmas
 * =====================================================================
 *  DE ONDE VÊM OS DADOS: do TurmaController (DTO já validado + id da URL).
 *
 *  REGRAS DE NEGÓCIO DAQUI (bons exemplos para explicar na apresentação):
 *   1) Não pode haver duas turmas com o mesmo nome          -> 409 Conflict
 *   2) Não pode EXCLUIR uma turma que ainda tem alunos     -> 409 Conflict
 *      (o banco também bloquearia pela chave estrangeira, mas aqui
 *       devolvemos uma mensagem clara em vez de um erro genérico)
 *   3) Turma que não existe                                 -> 404 Not Found
 *
 *  REAPROVEITAMENTO: o método buscarEntidade é PÚBLICO porque o
 *  AlunoService também usa (para achar a turma do aluno). Assim a regra
 *  "turma não encontrada" fica escrita num lugar só.
 *
 *  ADAPTANDO PARA OUTRO TEMA: troque Turma pelo "pai" (Categoria, Autor...)
 *  e Aluno pelo "filho" (Produto, Livro...). As regras são as mesmas.
 * =====================================================================
 */
@Service
public class TurmaService {

    private final TurmaRepository repository;
    private final AlunoRepository alunoRepository; // para listar os alunos da turma e checar se tem alunos

    // Injeção de dependência: o Spring entrega os dois repositories prontos
    public TurmaService(TurmaRepository repository, AlunoRepository alunoRepository) {
        this.repository = repository;
        this.alunoRepository = alunoRepository;
    }

    // ---------------------------------------------------------------
    // CADASTRAR (POST /turmas)
    // ---------------------------------------------------------------
    @Transactional
    public TurmaResponseDTO salvar(TurmaRequestDTO dto) {
        String nome = dto.getNome().trim();
        // REGRA 1: nome não pode repetir
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioException("Já existe uma turma com o nome " + nome);
        }
        Turma turma = new Turma();
        turma.setNome(nome);
        turma.setAnoLetivo(dto.getAnoLetivo());
        return TurmaResponseDTO.de(repository.save(turma)); // INSERT
    }

    // LISTAR (GET /turmas)
    @Transactional(readOnly = true)
    public List<TurmaResponseDTO> listar() {
        return repository.findAll().stream().map(TurmaResponseDTO::de).toList();
    }

    // BUSCAR (GET /turmas/{id})
    @Transactional(readOnly = true)
    public TurmaResponseDTO buscarPorId(Long id) {
        return TurmaResponseDTO.de(buscarEntidade(id));
    }

    // ---------------------------------------------------------------
    // ATUALIZAR (PUT /turmas/{id})
    // Regra: o novo nome não pode ser de OUTRA turma (a própria pode manter o dela)
    // ---------------------------------------------------------------
    @Transactional
    public TurmaResponseDTO atualizar(Long id, TurmaRequestDTO dto) {
        Turma turma = buscarEntidade(id);
        String nome = dto.getNome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new RegraNegocioException("Já existe uma turma com o nome " + nome);
        }
        turma.setNome(nome);
        turma.setAnoLetivo(dto.getAnoLetivo());
        return TurmaResponseDTO.de(repository.save(turma)); // UPDATE
    }

    // ---------------------------------------------------------------
    // EXCLUIR (DELETE /turmas/{id})
    // REGRA 2: só exclui se não tiver aluno nenhum.
    // ---------------------------------------------------------------
    @Transactional
    public void excluir(Long id) {
        Turma turma = buscarEntidade(id);
        if (alunoRepository.existsByTurmaId(id)) {
            throw new RegraNegocioException("Não é possível excluir a turma " + turma.getNome()
                    + " porque ela ainda tem alunos. Mova ou exclua os alunos primeiro.");
        }
        repository.delete(turma);
    }

    // ---------------------------------------------------------------
    // ALUNOS DE UMA TURMA (GET /turmas/{id}/alunos)
    // Primeiro confere se a turma existe (senão 404, em vez de lista vazia).
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<AlunoResponseDTO> listarAlunos(Long id) {
        buscarEntidade(id); // só para lançar 404 se a turma não existir
        return alunoRepository.findByTurmaId(id).stream().map(AlunoResponseDTO::de).toList();
    }

    // PÚBLICO: também usado pelo AlunoService.
    // Busca a turma ou lança 404 (vai para o GlobalExceptionHandler).
    public Turma buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma com id " + id + " não encontrada"));
    }
}
