package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
 * =====================================================================
 *  DTO DE ENTRADA (Request) - usado no POST e no PUT de /alunos
 * =====================================================================
 *  DTO = Data Transfer Object = "objeto só para carregar dados".
 *
 *  DE ONDE VÊM OS DADOS?
 *   Do CORPO (body) da requisição, em JSON. Exemplo enviado pelo Postman:
 *       { "nome": "Ana", "idade": 17, "turmaId": 1 }
 *   O Spring (biblioteca Jackson) lê esse JSON e chama os setters:
 *       setNome("Ana"), setIdade(17), setTurmaId(1)
 *   -> por isso os NOMES das chaves do JSON têm que ser iguais aos atributos.
 *
 *  POR QUE "turmaId" E NÃO A TURMA INTEIRA?
 *   O cliente só precisa dizer QUAL turma (o número). Quem busca a turma
 *   no banco (e confere se ela existe) é o AlunoService.
 *   Na entidade Aluno fica o objeto Turma; aqui no DTO, só o id.
 *
 *  PARA ONDE VAI?
 *   Controller recebe -> passa para o Service -> Service monta a entidade Aluno.
 *
 *  POR QUE NÃO RECEBER A ENTIDADE ALUNO DIRETO?
 *   - O cliente não pode mandar o "id" (quem gera é o banco). Aqui nem existe id.
 *   - As regras de validação ficam aqui, separadas do banco.
 *   - Se a tabela mudar, o "contrato" da API não muda junto.
 *
 *  VALIDAÇÃO: as anotações abaixo só funcionam porque o controller
 *  usa @Valid. Se alguma regra falhar, o Spring lança
 *  MethodArgumentNotValidException -> GlobalExceptionHandler -> HTTP 400.
 * =====================================================================
 */
public class AlunoRequestDTO {

    // @NotBlank: não pode ser null, nem "", nem "   " (só espaços). Usado em textos.
    // @Size(max=100): no máximo 100 caracteres (igual ao VARCHAR(100) do banco).
    // message = o texto que aparece no JSON de erro.
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    // @NotNull: não pode faltar. (Para números usa @NotNull, não @NotBlank)
    // @Min/@Max: faixa de valores permitida.
    @NotNull(message = "A idade é obrigatória")
    @Min(value = 1, message = "A idade deve ser no mínimo 1")
    @Max(value = 120, message = "A idade deve ser no máximo 120")
    private Integer idade;

    // Só o NÚMERO da turma. Se não existir, o service responde 404.
    @NotNull(message = "A turma é obrigatória (informe turmaId)")
    private Long turmaId;

    // Getters e setters: o Jackson usa os SETTERS para preencher a partir do JSON;
    // o Service usa os GETTERS para ler os valores.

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
