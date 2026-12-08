package com.example.demo.service;

import com.example.demo.dto.AlunoPatchDTO;
import com.example.demo.dto.AlunoRequestDTO;
import com.example.demo.dto.AlunoResponseDTO;
import com.example.demo.entity.Aluno;
import com.example.demo.entity.Turma;
import com.example.demo.exception.RecursoNaoEncontradoException;
import com.example.demo.repository.AlunoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/*
 * =====================================================================
 *  TESTE UNITÁRIO DO AlunoService
 * =====================================================================
 *  Testa SÓ as regras do service, sem banco e sem subir o Spring.
 *  Como? Com MOCK: dependências "de mentira" (Mockito), em que NÓS
 *  dizemos o que cada método devolve.
 *
 *  Padrão de cada teste (AAA):
 *   Arrange (preparar) -> monta os dados e diz o que o mock responde (when...thenReturn)
 *   Act     (agir)     -> chama o método do service
 *   Assert  (conferir) -> verifica o resultado (assertEquals / assertThrows / verify)
 *
 *  Rodar: mvnw test   (ou botão "Run" ao lado da classe na IDE)
 * =====================================================================
 */
@ExtendWith(MockitoExtension.class) // liga o Mockito neste teste
class AlunoServiceTest {

    @Mock // cria um AlunoRepository falso
    private AlunoRepository repository;

    @Mock // cria um TurmaService falso
    private TurmaService turmaService;

    @InjectMocks // cria um AlunoService de verdade, entregando os falsos no construtor
    private AlunoService service;

    // Auxiliar: monta uma turma de exemplo
    private Turma turma(Long id, String nome) {
        Turma t = new Turma();
        t.setId(id);
        t.setNome(nome);
        t.setAnoLetivo(2026);
        return t;
    }

    @Test
    void salvarDeveRetornarAlunoComIdETurma() {
        // Arrange
        AlunoRequestDTO dto = new AlunoRequestDTO();
        dto.setNome("  Ana  ");
        dto.setIdade(17);
        dto.setTurmaId(1L);

        when(turmaService.buscarEntidade(1L)).thenReturn(turma(1L, "3A"));
        // "quando chamarem save com qualquer Aluno, coloque id 1 nele e devolva" (simula o banco gerando o id)
        when(repository.save(any(Aluno.class))).thenAnswer(inv -> {
            Aluno a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        // Act
        AlunoResponseDTO resposta = service.salvar(dto);

        // Assert
        assertEquals(1L, resposta.getId());
        assertEquals("Ana", resposta.getNome()); // espaços removidos
        assertEquals("3A", resposta.getTurmaNome());
    }

    @Test
    void salvarComTurmaInexistenteDeveLancar404ENaoSalvar() {
        AlunoRequestDTO dto = new AlunoRequestDTO();
        dto.setNome("Ana");
        dto.setIdade(17);
        dto.setTurmaId(99L);

        when(turmaService.buscarEntidade(99L))
                .thenThrow(new RecursoNaoEncontradoException("Turma com id 99 não encontrada"));

        assertThrows(RecursoNaoEncontradoException.class, () -> service.salvar(dto));
        verify(repository, never()).save(any()); // não pode ter salvado nada
    }

    @Test
    void buscarPorIdInexistenteDeveLancar404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void patchDeveTrocarSomenteATurma() {
        Aluno existente = new Aluno();
        existente.setId(1L);
        existente.setNome("Ana");
        existente.setIdade(17);
        existente.setTurma(turma(1L, "3A"));

        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(turmaService.buscarEntidade(2L)).thenReturn(turma(2L, "3B"));
        when(repository.save(any(Aluno.class))).thenAnswer(inv -> inv.getArgument(0));

        AlunoPatchDTO patch = new AlunoPatchDTO();
        patch.setTurmaId(2L); // só a turma

        AlunoResponseDTO resposta = service.atualizarParcial(1L, patch);

        assertEquals("Ana", resposta.getNome()); // não mudou
        assertEquals(17, resposta.getIdade());   // não mudou
        assertEquals("3B", resposta.getTurmaNome()); // mudou
    }

    @Test
    void excluirInexistenteDeveLancar404ENaoApagarNada() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.excluir(5L));
        // verify: confere que o delete NUNCA foi chamado
        verify(repository, never()).delete(any());
    }
}
