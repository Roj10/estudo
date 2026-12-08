package com.example.demo.service;

import com.example.demo.dto.TurmaRequestDTO;
import com.example.demo.entity.Turma;
import com.example.demo.exception.RegraNegocioException;
import com.example.demo.repository.AlunoRepository;
import com.example.demo.repository.TurmaRepository;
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
 * Testes das REGRAS DE NEGÓCIO do TurmaService (sem banco, com Mockito).
 * Mesma ideia do AlunoServiceTest: preparar -> agir -> conferir.
 */
@ExtendWith(MockitoExtension.class)
class TurmaServiceTest {

    @Mock
    private TurmaRepository repository;

    @Mock
    private AlunoRepository alunoRepository;

    @InjectMocks
    private TurmaService service;

    @Test
    void naoDeveCadastrarTurmaComNomeRepetido() {
        TurmaRequestDTO dto = new TurmaRequestDTO();
        dto.setNome("3A");
        dto.setAnoLetivo(2026);

        when(repository.existsByNomeIgnoreCase("3A")).thenReturn(true); // "já existe"

        assertThrows(RegraNegocioException.class, () -> service.salvar(dto)); // -> 409
        verify(repository, never()).save(any());
    }

    @Test
    void naoDeveExcluirTurmaQueTemAlunos() {
        Turma turma = new Turma();
        turma.setId(1L);
        turma.setNome("3A");
        turma.setAnoLetivo(2026);

        when(repository.findById(1L)).thenReturn(Optional.of(turma));
        when(alunoRepository.existsByTurmaId(1L)).thenReturn(true); // "tem alunos"

        assertThrows(RegraNegocioException.class, () -> service.excluir(1L)); // -> 409
        verify(repository, never()).delete(any());
    }
}
