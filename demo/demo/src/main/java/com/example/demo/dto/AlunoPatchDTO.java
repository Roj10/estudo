package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/*
 * =====================================================================
 *  DTO DO PATCH (atualização PARCIAL) - usado em PATCH /alunos/{id}
 * =====================================================================
 *  Diferença entre PUT e PATCH:
 *   PUT   -> manda o aluno INTEIRO; todos os campos obrigatórios (usa AlunoRequestDTO).
 *   PATCH -> manda SÓ o que quer mudar. Exemplo clássico: TROCAR O ALUNO DE TURMA:
 *              { "turmaId": 2 }
 *            Os campos que não vieram chegam como null e NÃO são alterados
 *            (quem decide isso é o AlunoService.atualizarParcial).
 *
 *  Por isso aqui NÃO tem @NotNull/@NotBlank: todos são opcionais.
 *  Mas, SE o campo vier, ele tem que ser válido:
 *   @Pattern(".*\\S.*") -> se vier texto, precisa ter pelo menos 1 letra que não seja espaço.
 *                          (null passa, porque as validações ignoram null)
 * =====================================================================
 */
public class AlunoPatchDTO {

    @Pattern(regexp = ".*\\S.*", message = "O nome não pode ser vazio")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    @Min(value = 1, message = "A idade deve ser no mínimo 1")
    @Max(value = 120, message = "A idade deve ser no máximo 120")
    private Integer idade;

    // Se vier, o aluno muda de turma (o service confere se a turma existe)
    private Long turmaId;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
    }

    public Long getTurmaId() {
        return turmaId;
    }

    public void setTurmaId(Long turmaId) {
        this.turmaId = turmaId;
    }
}
