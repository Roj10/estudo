package com.example.demo.service;

import com.example.demo.dto.AlunoPatchDTO;
import com.example.demo.dto.AlunoRequestDTO;
import com.example.demo.dto.AlunoResponseDTO;
import com.example.demo.entity.Aluno;
import com.example.demo.entity.Turma;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.repository.AlunoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * =====================================================================
 *  SERVICE DE ALUNO  ->  onde ficam as REGRAS DE NEGÓCIO
 * =====================================================================
 *  DE ONDE VÊM OS DADOS?
 *   Do AlunoController, que já entrega o DTO validado e o id da URL.
 *
 *  O QUE FAZ?
 *   1) Converte DTO -> Entidade (para salvar)
 *   2) Aplica as regras (ex.: aluno tem que existir; a TURMA informada tem
 *      que existir; tirar espaços do nome; no PATCH só mudar o que veio)
 *   3) Chama o Repository para falar com o banco
 *   4) Converte Entidade -> ResponseDTO (para devolver)
 *
 *  O QUE NÃO FAZ?
 *   Não sabe nada de HTTP: não monta status 201/404, não lê URL.
 *   Quando algo dá errado, só LANÇA uma exceção (ex.: RecursoNaoEncontradoException)
 *   e o GlobalExceptionHandler decide o status HTTP.
 *
 *  RELACIONAMENTO: o DTO traz só "turmaId" (um número). Aqui o service
 *  transforma esse número no OBJETO Turma (buscando no banco pelo
 *  TurmaService) e coloca no aluno com aluno.setTurma(turma).
 *
 *  Por que separar do controller? Requisito da entrega: "as regras de
 *  negócio não deverão ficar concentradas nos controllers". Assim a regra
 *  pode ser reaproveitada e testada sem HTTP (veja AlunoServiceTest).
 * =====================================================================
 */
@Service // marca como "componente de serviço": o Spring cria UM objeto desta classe e injeta onde precisar
public class AlunoService {

    // final = depois de receber no construtor, nunca muda
    private final AlunoRepository repository;
    private final TurmaService turmaService; // um service pode usar outro service (reaproveitamento)

    // INJEÇÃO DE DEPENDÊNCIA pelo construtor:
    // nós NÃO fazemos "new AlunoRepository()". O Spring vê que o construtor
    // pede essas dependências e entrega as que ele mesmo criou.
    public AlunoService(AlunoRepository repository, TurmaService turmaService) {
        this.repository = repository;
        this.turmaService = turmaService;
    }

    // ---------------------------------------------------------------
    // CADASTRAR  (chamado por POST /alunos)
    // Caminho: DTO -> busca a Turma pelo turmaId (404 se não existir)
    //          -> new Aluno() -> repository.save -> INSERT -> DTO de resposta
    // ---------------------------------------------------------------
    // @Transactional: tudo dentro do método é UMA transação no banco.
    // Se der erro no meio, o banco desfaz tudo (rollback). Se der certo, confirma (commit).
    @Transactional
    public AlunoResponseDTO salvar(AlunoRequestDTO dto) {
        Aluno aluno = new Aluno();      // entidade nova, ainda sem id
        preencher(aluno, dto);          // copia nome, idade e coloca a turma
        Aluno salvo = repository.save(aluno); // INSERT; o banco gera o id e o save devolve o aluno COM id
        return AlunoResponseDTO.de(salvo);    // converte para o formato de saída
    }

    // ---------------------------------------------------------------
    // LISTAR TODOS  (GET /alunos)
    // findAll() -> List<Aluno> -> stream (passa um por um) -> converte cada um em DTO -> lista
    // ---------------------------------------------------------------
    // readOnly = true: avisa que só vai LER (o banco/Hibernate otimiza)
    @Transactional(readOnly = true)
    public List<AlunoResponseDTO> listar() {
        return repository.findAll()
                .stream()
                .map(AlunoResponseDTO::de)   // mesma coisa que: aluno -> AlunoResponseDTO.de(aluno)
                .toList();
    }

    // ---------------------------------------------------------------
    // BUSCAR POR ID  (GET /alunos/{id})
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public AlunoResponseDTO buscarPorId(Long id) {
        return AlunoResponseDTO.de(buscarEntidade(id)); // se não existir, buscarEntidade lança 404
    }

    // ---------------------------------------------------------------
    // ATUALIZAR TUDO  (PUT /alunos/{id})
    // 1) busca o aluno existente (ou 404)  2) sobrescreve todos os campos  3) save
    // Como o aluno JÁ tem id, o save faz UPDATE em vez de INSERT.
    // ---------------------------------------------------------------
    @Transactional
    public AlunoResponseDTO atualizar(Long id, AlunoRequestDTO dto) {
        Aluno aluno = buscarEntidade(id);
        preencher(aluno, dto);
        return AlunoResponseDTO.de(repository.save(aluno));
    }

    // ---------------------------------------------------------------
    // ATUALIZAR PARTE  (PATCH /alunos/{id})
    // Regra: só altera o campo que veio preenchido (diferente de null).
    // Ex.: veio { "turmaId": 2 } -> o aluno muda de turma; nome e idade ficam.
    // ---------------------------------------------------------------
    @Transactional
    public AlunoResponseDTO atualizarParcial(Long id, AlunoPatchDTO dto) {
        Aluno aluno = buscarEntidade(id);
        if (dto.getNome() != null) {
            aluno.setNome(dto.getNome().trim()); // trim() tira espaços do começo e do fim
        }
        if (dto.getIdade() != null) {
            aluno.setIdade(dto.getIdade());
        }
        if (dto.getTurmaId() != null) {
            aluno.setTurma(turmaService.buscarEntidade(dto.getTurmaId())); // 404 se a turma não existir
        }
        return AlunoResponseDTO.de(repository.save(aluno));
    }

    // ---------------------------------------------------------------
    // EXCLUIR  (DELETE /alunos/{id})
    // Busca primeiro: se não existir, lança 404 (em vez de "apagar nada" em silêncio).
    // ---------------------------------------------------------------
    @Transactional
    public void excluir(Long id) {
        Aluno aluno = buscarEntidade(id);
        repository.delete(aluno); // DELETE FROM aluno WHERE id = ?
    }

    // ================= MÉTODOS AUXILIARES (private = só usados aqui dentro) =================

    // Busca no banco; se não achar, LANÇA a exceção.
    // findById devolve Optional<Aluno>: "pode ter ou não".
    // orElseThrow: "se tiver, me dá o aluno; se não, lança esta exceção".
    // A exceção sobe até o GlobalExceptionHandler, que responde 404.
    private Aluno buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno com id " + id + " não encontrado"));
    }

    // Copia os dados do DTO para a entidade (usado no POST e no PUT, para não repetir código).
    // A turma: transforma o NÚMERO (turmaId) no OBJETO Turma buscado no banco.
    private void preencher(Aluno aluno, AlunoRequestDTO dto) {
        Turma turma = turmaService.buscarEntidade(dto.getTurmaId()); // 404 se não existir
        aluno.setNome(dto.getNome().trim());
        aluno.setIdade(dto.getIdade());
        aluno.setTurma(turma);
    }
}
