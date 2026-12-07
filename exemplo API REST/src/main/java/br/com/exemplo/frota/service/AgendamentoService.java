package br.com.exemplo.frota.service;

import br.com.exemplo.frota.dto.AgendamentoRequest;
import br.com.exemplo.frota.dto.AgendamentoResponse;
import br.com.exemplo.frota.dto.CancelamentoResponse;
import br.com.exemplo.frota.entity.Agendamento;
import br.com.exemplo.frota.entity.StatusAgendamento;
import br.com.exemplo.frota.entity.Veiculo;
import br.com.exemplo.frota.exception.ConflitoException;
import br.com.exemplo.frota.exception.RecursoNaoEncontradoException;
import br.com.exemplo.frota.exception.RegraNegocioException;
import br.com.exemplo.frota.repository.AgendamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// SERVICE dos agendamentos: aqui estão TODAS as regras de negócio do enunciado
// (veículo existe e está ativo, capacidade, período, conflito, status inicial, cancelamento).
@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;  // para salvar/buscar agendamentos
    private final VeiculoService veiculoService;     // para buscar o veículo (reaproveita o 404 de lá)

    // Injeção de dependência: o Spring entrega os dois prontos.
    public AgendamentoService(AgendamentoRepository repository, VeiculoService veiculoService) {
        this.repository = repository;
        this.veiculoService = veiculoService;
    }

    // ===================== CRIAR (POST /agendamentos) =====================
    @Transactional
    public AgendamentoResponse criar(AgendamentoRequest dados) {
        // 1) O veículo informado existe? Se não, lança 404.
        Veiculo veiculo = veiculoService.buscarEntidade(dados.veiculoId());

        // 2) Confere as regras. 0L = não há agendamento a ignorar na busca de conflito
        //    (ele ainda não existe, e nenhum registro tem id 0).
        validarRegras(dados, veiculo, 0L);

        // 3) Cria a entidade e copia os dados.
        Agendamento agendamento = new Agendamento();
        preencher(agendamento, dados, veiculo);

        // 4) Status inicial SEMPRE definido pelo sistema (o cliente não escolhe).
        agendamento.setStatus(StatusAgendamento.AGENDADO);

        // 5) Salva e devolve o DTO de resposta.
        return AgendamentoResponse.de(repository.save(agendamento));
    }

    // ===================== LISTAR (GET /agendamentos) =====================
    // veiculoId e status são opcionais: chegam null quando não informados na URL.
    public List<AgendamentoResponse> listar(Long veiculoId, StatusAgendamento status) {
        List<Agendamento> lista;

        // Escolhe a consulta certa conforme os filtros recebidos:
        if (veiculoId != null && status != null) {
            lista = repository.findByVeiculoIdAndStatus(veiculoId, status);  // os dois filtros
        } else if (veiculoId != null) {
            lista = repository.findByVeiculoId(veiculoId);                   // só veículo
        } else if (status != null) {
            lista = repository.findByStatus(status);                         // só status
        } else {
            lista = repository.findAll();                                    // sem filtro: todos
        }

        // Converte cada entidade em DTO. Lista vazia vira [] no JSON.
        return lista.stream().map(AgendamentoResponse::de).toList();
    }

    // ===================== BUSCAR (GET /agendamentos/{id}) =====================
    public AgendamentoResponse buscarPorId(Long id) {
        return AgendamentoResponse.de(buscarEntidade(id));
    }

    // ===================== ATUALIZAR (PUT /agendamentos/{id}) =====================
    @Transactional
    public AgendamentoResponse atualizar(Long id, AgendamentoRequest dados) {
        // 1) O agendamento existe? Se não, 404.
        Agendamento agendamento = buscarEntidade(id);

        // 2) O (novo) veículo existe? Se não, 404.
        Veiculo veiculo = veiculoService.buscarEntidade(dados.veiculoId());

        // 3) Confere as regras passando o PRÓPRIO id:
        //    assim o agendamento não é considerado conflito com ele mesmo.
        validarRegras(dados, veiculo, id);

        // 4) Copia os novos dados. O id e o status NÃO são alterados (o enunciado exige preservar).
        preencher(agendamento, dados, veiculo);

        // 5) Salva (como a entidade já tem id, o save faz UPDATE em vez de INSERT).
        return AgendamentoResponse.de(repository.save(agendamento));
    }

    // ===================== CANCELAR (PATCH /agendamentos/{id}/cancelamento) =====================
    @Transactional
    public CancelamentoResponse cancelar(Long id) {
        // 1) Existe? Se não, 404.
        Agendamento agendamento = buscarEntidade(id);

        // 2) Já está cancelado? Não pode cancelar de novo -> 409.
        if (agendamento.getStatus() == StatusAgendamento.CANCELADO) {
            throw new ConflitoException("Este agendamento já está cancelado");
        }

        // 3) Já foi concluído? Não pode cancelar -> 409.
        if (agendamento.getStatus() == StatusAgendamento.CONCLUIDO) {
            throw new ConflitoException("Um agendamento concluído não pode ser cancelado");
        }

        // 4) Muda só o status (não apaga o registro) e salva.
        agendamento.setStatus(StatusAgendamento.CANCELADO);
        repository.save(agendamento);

        // 5) Devolve a resposta curta pedida no enunciado.
        return new CancelamentoResponse(agendamento.getId(), agendamento.getMotorista(), agendamento.getStatus());
    }

    // =====================================================================
    //  MÉTODOS AUXILIARES (private = só usados dentro desta classe)
    // =====================================================================

    // Busca o agendamento pelo id ou lança 404.
    private Agendamento buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado: id " + id));
    }

    // Todas as regras de negócio, num lugar só (usado por criar e atualizar).
    // A ordem importa: primeiro as verificações simples, por último a que consulta o banco.
    private void validarRegras(AgendamentoRequest dados, Veiculo veiculo, Long idIgnorado) {

        // REGRA 1: o veículo precisa estar ativo.
        if (!veiculo.getAtivo()) {
            throw new RegraNegocioException("O veículo está inativo e não aceita novos agendamentos");
        }

        // REGRA 2: passageiros não podem passar da capacidade do veículo.
        if (dados.quantidadePassageiros() > veiculo.getCapacidade()) {
            throw new RegraNegocioException("Quantidade de passageiros (" + dados.quantidadePassageiros()
                    + ") excede a capacidade do veículo (" + veiculo.getCapacidade() + ")");
        }

        // REGRA 3: o início precisa ser ANTES do término.
        // isBefore devolve true se início < fim; o "!" inverte: entra no if quando NÃO for antes.
        if (!dados.dataHoraInicio().isBefore(dados.dataHoraFim())) {
            throw new RegraNegocioException("A data/hora de início deve ser anterior à data/hora de término");
        }

        // REGRA 4: não pode haver outro agendamento AGENDADO do mesmo veículo no mesmo horário.
        // A conta é feita no BANCO, pela consulta do repository.
        long conflitos = repository.contarConflitos(
                veiculo.getId(),               // mesmo veículo
                StatusAgendamento.AGENDADO,    // só os agendados bloqueiam
                dados.dataHoraInicio(),        // início do período pedido
                dados.dataHoraFim(),           // fim do período pedido
                idIgnorado);                   // não comparar consigo mesmo (na atualização)

        if (conflitos > 0) {
            throw new ConflitoException("Já existe um agendamento para este veículo nesse horário");
        }
    }

    // Copia os dados do DTO para a entidade (usado por criar e atualizar).
    // Repare que NÃO mexe no id nem no status.
    private void preencher(Agendamento agendamento, AgendamentoRequest dados, Veiculo veiculo) {
        agendamento.setMotorista(dados.motorista());
        agendamento.setEmailMotorista(dados.emailMotorista());
        agendamento.setQuantidadePassageiros(dados.quantidadePassageiros());
        agendamento.setDataHoraInicio(dados.dataHoraInicio());
        agendamento.setDataHoraFim(dados.dataHoraFim());
        agendamento.setDestino(dados.destino());
        agendamento.setVeiculo(veiculo);  // liga o agendamento ao veículo (preenche veiculo_id no banco)
    }
}
