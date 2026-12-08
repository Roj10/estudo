package com.example.demo.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/*
 * =====================================================================
 *  TRATAMENTO GLOBAL DE ERROS  ->  "pega" as exceções de TODA a API
 * =====================================================================
 *  @RestControllerAdvice: o Spring fica "escutando" todos os controllers.
 *  Quando uma exceção escapa de um controller (ou do service que ele chamou),
 *  o Spring procura aqui um método @ExceptionHandler daquele TIPO de exceção
 *  e usa a resposta que ele devolver.
 *
 *  Vantagem: nenhum controller precisa de try/catch, e todo erro sai
 *  no mesmo formato (ErroResponse).
 *
 *  TABELA (exceção -> status):
 *   RecursoNaoEncontradoException        -> 404  (lançada pelos services)
 *   RegraNegocioException                -> 409  (lançada pelos services)
 *   MethodArgumentNotValidException      -> 400  (@Valid falhou)
 *   HttpMessageNotReadableException      -> 400  (JSON quebrado / tipo errado)
 *   MethodArgumentTypeMismatchException  -> 400  (/alunos/abc)
 *   NoResourceFoundException             -> 404  (rota que não existe)
 *   HttpRequestMethodNotSupportedException -> 405 (ex.: DELETE em /alunos)
 *   HttpMediaTypeNotSupportedException   -> 415  (corpo sem Content-Type JSON)
 *   DataIntegrityViolationException      -> 409  (restrição do banco)
 *   Exception (qualquer outra)           -> 500
 *
 *  OBS.: 401 e 403 NÃO passam por aqui, porque são barrados ANTES do
 *  controller, pelo Spring Security. Eles são tratados em
 *  security/ErroSegurancaHandler, no mesmo formato JSON.
 * =====================================================================
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Logger = escreve no console. Usado para registrar erros inesperados (500).
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404 - registro não existe. A mensagem vem de quem lançou (ex.: "Aluno com id 99 não encontrado")
    // HttpServletRequest req = a requisição atual; usamos para pegar a URL (req.getRequestURI())
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    // 409 - regra de negócio violada (ex.: e-mail já cadastrado)
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> regraNegocio(RegraNegocioException ex, HttpServletRequest req) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage(), req);
    }

    // 400 - VALIDAÇÃO: lançada quando um DTO com @Valid tem campo inválido.
    // A exceção traz a lista de campos que falharam; montamos um mapa campo -> mensagem.
    // Ex.: { "nome": "O nome é obrigatório", "idade": "A idade deve ser no mínimo 1" }
    // As mensagens são as do "message = ..." das anotações nos DTOs.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> campos = new LinkedHashMap<>(); // LinkedHashMap mantém a ordem
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            // putIfAbsent: se um campo tiver 2 erros, fica só o primeiro
            campos.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }
        ErroResponse corpo = ErroResponse.of(400, "Bad Request",
                "Um ou mais campos estão inválidos", req.getRequestURI(), campos);
        return ResponseEntity.badRequest().body(corpo);
    }

    // 400 - JSON mal formatado (faltou vírgula/chave) ou tipo errado ("idade": "abc"),
    // ou valor de enum inexistente ("perfil": "CHEFE"), ou corpo vazio.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return resposta(HttpStatus.BAD_REQUEST, "Corpo da requisição ausente ou mal formatado", req);
    }

    // 400 - parâmetro da URL com tipo errado: /alunos/abc ("abc" não vira Long)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return resposta(HttpStatus.BAD_REQUEST, "Valor inválido para o parâmetro '" + ex.getName() + "'", req);
    }

    // 404 - rota que não existe (ex.: /professores)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> rotaInexistente(NoResourceFoundException ex, HttpServletRequest req) {
        return resposta(HttpStatus.NOT_FOUND, "Recurso não encontrado", req);
    }

    // 405 - a rota existe, mas não com este método (ex.: DELETE /alunos sem id)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponse> metodoNaoSuportado(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return resposta(HttpStatus.METHOD_NOT_ALLOWED, "Método " + ex.getMethod() + " não suportado nesta rota", req);
    }

    // 415 - mandou corpo sem o header "Content-Type: application/json" (ou com outro formato)
    // No Postman: Body -> raw -> escolher JSON no menu à direita.
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroResponse> formatoNaoSuportado(HttpMediaTypeNotSupportedException ex, HttpServletRequest req) {
        return resposta(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Envie o corpo em JSON (Content-Type: application/json)", req);
    }

    // 409 - o BANCO recusou por alguma restrição (UNIQUE, CHECK...) que escapou das validações
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> integridade(DataIntegrityViolationException ex, HttpServletRequest req) {
        return resposta(HttpStatus.CONFLICT, "Operação viola uma restrição do banco de dados", req);
    }

    // 500 - "rede de segurança": qualquer outro erro que não previmos.
    // Mostra o erro completo no CONSOLE (para o desenvolvedor), mas para o cliente
    // devolve só uma mensagem genérica (não expõe detalhes internos = segurança).
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> erroGenerico(Exception ex, HttpServletRequest req) {
        log.error("Erro inesperado em {}", req.getRequestURI(), ex);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno no servidor", req);
    }

    // Auxiliar: monta o ErroResponse + ResponseEntity com o status (evita repetir código)
    private ResponseEntity<ErroResponse> resposta(HttpStatus status, String mensagem, HttpServletRequest req) {
        ErroResponse corpo = ErroResponse.of(status.value(), status.getReasonPhrase(), mensagem, req.getRequestURI());
        return ResponseEntity.status(status).body(corpo);
    }
}
