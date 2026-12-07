package br.com.exemplo.frota.repository;

import br.com.exemplo.frota.entity.Agendamento;
import br.com.exemplo.frota.entity.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

// Repository dos agendamentos: além dos métodos prontos (save, findAll, findById...),
// tem os filtros e a consulta de conflito de horário.
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // ---------------- FILTROS (query methods) ----------------
    // O Spring LÊ O NOME do método e monta o SQL sozinho.
    // Os nomes usam os ATRIBUTOS da entidade (não as colunas do banco).

    // "busque onde veiculo.id = ?"  -> usado em GET /agendamentos?veiculoId=1
    List<Agendamento> findByVeiculoId(Long veiculoId);

    // "busque onde status = ?"  -> usado em GET /agendamentos?status=AGENDADO
    List<Agendamento> findByStatus(StatusAgendamento status);

    // "busque onde veiculo.id = ? E status = ?"  -> os dois filtros juntos
    List<Agendamento> findByVeiculoIdAndStatus(Long veiculoId, StatusAgendamento status);

    // ---------------- CONFLITO DE HORÁRIO ----------------
    // @Query = consulta escrita à mão em JPQL (parecido com SQL, mas usa nomes de
    // CLASSE e ATRIBUTOS: "Agendamento", "dataHoraInicio", em vez de tabela e coluna).
    //
    // Conta quantos agendamentos "batem" com o período informado:
    //   - do mesmo veículo                     (a.veiculo.id = :veiculoId)
    //   - com status AGENDADO                  (cancelados/concluídos não bloqueiam)
    //   - cujo período se sobrepõe ao novo:    começa antes do novo terminar
    //                                          E termina depois do novo começar
    //   - que não seja o próprio agendamento   (importante na ATUALIZAÇÃO)
    //
    // Usa < e > (e não <= e >=) para permitir "encostar":
    // um termina às 14:00 e outro começa às 14:00 = sem conflito.
    @Query("""
            SELECT COUNT(a) FROM Agendamento a
            WHERE a.veiculo.id = :veiculoId
              AND a.status = :status
              AND a.dataHoraInicio < :fim
              AND a.dataHoraFim > :inicio
              AND a.id <> :idIgnorado
            """)
    // @Param("x") liga o parâmetro do método ao ":x" da consulta.
    // Retorna a quantidade de conflitos: se for maior que 0, há conflito.
    long contarConflitos(@Param("veiculoId") Long veiculoId,
                         @Param("status") StatusAgendamento status,
                         @Param("inicio") LocalDateTime inicio,
                         @Param("fim") LocalDateTime fim,
                         @Param("idIgnorado") Long idIgnorado);
}
