package br.com.exemplo.frota.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// ENTIDADE que representa a tabela "agendamentos" (criada na migration V2).
// É o lado "N" do relacionamento: vários agendamentos podem apontar para o mesmo veículo.

@Entity
@Table(name = "agendamentos")
public class Agendamento {

    @Id                                                  // chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // número gerado pelo banco
    private Long id;

    // O Spring converte camelCase (Java) <-> snake_case (banco) automaticamente:
    private String motorista;               // coluna motorista
    private String emailMotorista;          // coluna email_motorista
    private Integer quantidadePassageiros;  // coluna quantidade_passageiros
    private LocalDateTime dataHoraInicio;   // coluna data_hora_inicio (data + hora, sem fuso)
    private LocalDateTime dataHoraFim;      // coluna data_hora_fim
    private String destino;                 // coluna destino

    // @Enumerated(EnumType.STRING): grava o NOME do enum ("AGENDADO") no banco.
    // Sem isso, gravaria a posição (0, 1, 2), e a migration espera texto.
    @Enumerated(EnumType.STRING)
    private StatusAgendamento status;

    // RELACIONAMENTO: muitos (Many) agendamentos para um (One) veículo.
    // No Java, aqui fica o objeto Veiculo inteiro;
    // no banco, fica só o id dele na coluna veiculo_id (a chave estrangeira).
    @ManyToOne
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    // ---------------- GETTERS E SETTERS ----------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMotorista() { return motorista; }
    public void setMotorista(String motorista) { this.motorista = motorista; }

    public String getEmailMotorista() { return emailMotorista; }
    public void setEmailMotorista(String emailMotorista) { this.emailMotorista = emailMotorista; }

    public Integer getQuantidadePassageiros() { return quantidadePassageiros; }
    public void setQuantidadePassageiros(Integer quantidadePassageiros) { this.quantidadePassageiros = quantidadePassageiros; }

    public LocalDateTime getDataHoraInicio() { return dataHoraInicio; }
    public void setDataHoraInicio(LocalDateTime dataHoraInicio) { this.dataHoraInicio = dataHoraInicio; }

    public LocalDateTime getDataHoraFim() { return dataHoraFim; }
    public void setDataHoraFim(LocalDateTime dataHoraFim) { this.dataHoraFim = dataHoraFim; }

    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }

    public StatusAgendamento getStatus() { return status; }
    public void setStatus(StatusAgendamento status) { this.status = status; }

    public Veiculo getVeiculo() { return veiculo; }
    public void setVeiculo(Veiculo veiculo) { this.veiculo = veiculo; }
}
