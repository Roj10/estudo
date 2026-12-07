package br.com.exemplo.frota.repository;

import br.com.exemplo.frota.entity.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

// REPOSITORY = a única camada que conversa com o banco (o "estoquista").
// Você escreve só a INTERFACE; o Spring Data JPA cria a implementação sozinho.
//
// JpaRepository<Veiculo, Long> = "repositório da entidade Veiculo, cujo id é do tipo Long".
// Só por estender JpaRepository, já vêm prontos:
//   save(veiculo)   -> insere ou atualiza
//   findAll()       -> lista todos
//   findById(id)    -> busca por id (devolve um Optional: pode estar vazio)
//   deleteById(id)  -> apaga
public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
    // Nenhum método extra é necessário para veículos.
}
