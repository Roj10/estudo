package br.com.exemplo.frota.service;

import br.com.exemplo.frota.dto.VeiculoRequest;
import br.com.exemplo.frota.dto.VeiculoResponse;
import br.com.exemplo.frota.entity.Veiculo;
import br.com.exemplo.frota.exception.RecursoNaoEncontradoException;
import br.com.exemplo.frota.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// SERVICE = o "chef": onde ficam as regras de negócio.
// Recebe DTOs do controller, usa o repository para falar com o banco
// e devolve DTOs de resposta.
@Service  // avisa ao Spring: "crie um objeto desta classe e gerencie para mim"
public class VeiculoService {

    // "final" = depois de preenchido no construtor, não muda mais.
    private final VeiculoRepository repository;

    // INJEÇÃO DE DEPENDÊNCIA pelo construtor:
    // o Spring cria o VeiculoRepository e entrega pronto aqui.
    // Você nunca escreve "new VeiculoRepository()".
    public VeiculoService(VeiculoRepository repository) {
        this.repository = repository;
    }

    // CADASTRAR um veículo (usado pelo POST /veiculos).
    // @Transactional: tudo dentro do método acontece junto ou nada acontece
    // (se der erro no meio, o banco volta como estava).
    @Transactional
    public VeiculoResponse criar(VeiculoRequest dados) {
        // 1) Cria uma entidade vazia e copia os dados do DTO para ela.
        Veiculo veiculo = new Veiculo();
        veiculo.setModelo(dados.modelo());
        veiculo.setPlaca(dados.placa());
        veiculo.setCapacidade(dados.capacidade());
        veiculo.setAtivo(dados.ativo());

        // 2) Salva no banco. O objeto devolvido já vem com o id gerado.
        Veiculo salvo = repository.save(veiculo);

        // 3) Converte a entidade em DTO de resposta.
        return VeiculoResponse.de(salvo);
    }

    // LISTAR todos os veículos (usado pelo GET /veiculos).
    // Se não houver nenhum, devolve lista vazia [] (nunca null).
    public List<VeiculoResponse> listar() {
        return repository.findAll()          // busca todas as entidades no banco
                .stream()                    // transforma a lista num "fluxo" para processar item a item
                .map(VeiculoResponse::de)    // converte cada Veiculo em VeiculoResponse
                .toList();                   // junta tudo de volta numa lista
    }

    // BUSCAR um veículo pelo id (usado pelo GET /veiculos/{id}).
    public VeiculoResponse buscarPorId(Long id) {
        return VeiculoResponse.de(buscarEntidade(id));
    }

    // Busca a ENTIDADE pelo id ou lança 404.
    // É pública porque o AgendamentoService também precisa dela
    // (para conferir se o veículo do agendamento existe).
    public Veiculo buscarEntidade(Long id) {
        // findById devolve um Optional: uma "caixa" que pode estar vazia.
        // orElseThrow: se a caixa estiver vazia, lança a exceção (vira 404 no TratadorDeErros).
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado: id " + id));
    }
}
