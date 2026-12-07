package br.com.exemplo.frota.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// ENTIDADE = classe Java que espelha uma tabela do banco.
// Cada objeto Veiculo = uma linha da tabela "veiculos".
// Cada atributo = uma coluna.
// A entidade fica DENTRO da aplicação: nunca é devolvida direto ao cliente (para isso existem os DTOs).

@Entity                    // "esta classe representa uma tabela"
@Table(name = "veiculos")  // "a tabela se chama veiculos" (criada na migration V1)
public class Veiculo {

    @Id                                                  // chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // quem gera o número é o banco (BIGSERIAL)
    private Long id;

    private String modelo;       // coluna modelo
    private String placa;        // coluna placa
    private Integer capacidade;  // coluna capacidade (máximo de passageiros)
    private Boolean ativo;       // coluna ativo (true = aceita agendamentos)

    // ---------------- GETTERS E SETTERS ----------------
    // get = ler o valor do atributo / set = alterar o valor.
    // O Hibernate e o resto do código usam estes métodos para acessar os campos privados.
    // (No IntelliJ: Alt+Insert -> Getter and Setter -> selecionar todos)

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public Integer getCapacidade() { return capacidade; }
    public void setCapacidade(Integer capacidade) { this.capacidade = capacidade; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}
