package com.exemplo.rpg.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converte TODA falha em JSON no formato {@link ApiError}. Estende
 * ResponseEntityExceptionHandler para que rotas inexistentes (404), metodos nao
 * permitidos (405) e Content-Type errado (415) tambem sigam o mesmo formato, e nao
 * caiam no handler generico de 500.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------- 400: validacao e corpo invalido ----------

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> campos.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return resposta(HttpStatus.BAD_REQUEST, "Erro de validação nos dados enviados", campos);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return resposta(HttpStatus.BAD_REQUEST,
                "Corpo da requisição ausente, JSON inválido ou valor de campo inválido "
                        + "(raridade aceita: COMUM, INCOMUM, RARO, EPICO ou LENDARIO)", null);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String nome = (ex instanceof MethodArgumentTypeMismatchException m) ? m.getName() : ex.getPropertyName();
        return resposta(HttpStatus.BAD_REQUEST, "Valor inválido para o parâmetro '" + nome + "'", null);
    }

    @ExceptionHandler(ReferenciaInvalidaException.class)
    public ResponseEntity<Object> tratarReferenciaInvalida(ReferenciaInvalidaException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        campos.put(ex.getCampo(), ex.getMessage());
        return resposta(HttpStatus.BAD_REQUEST, "Erro de validação nos dados enviados", campos);
    }

    // ---------- 404 ----------

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Object> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    // ---------- 409 ----------

    @ExceptionHandler({NomeDuplicadoException.class, CategoriaEmUsoException.class})
    public ResponseEntity<Object> tratarConflito(RuntimeException ex) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    /** Rede de seguranca do banco: UNIQUE / FOREIGN KEY violada (ex.: duas requisicoes simultaneas). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> tratarIntegridade(DataIntegrityViolationException ex) {
        log.warn("Violação de integridade: {}", ex.getMostSpecificCause().getMessage());
        return resposta(HttpStatus.CONFLICT,
                "Operação não permitida: o registro está duplicado ou em uso por outro registro", null);
    }

    // ---------- demais erros padrao do Spring MVC (404 de rota, 405, 415...) ----------

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        HttpStatus http = HttpStatus.resolve(statusCode.value());
        String erro = http != null ? http.getReasonPhrase() : "Erro";
        String mensagem = (body instanceof org.springframework.http.ProblemDetail pd && pd.getDetail() != null)
                ? pd.getDetail()
                : erro;
        return ResponseEntity.status(statusCode).headers(headers)
                .body(ApiError.of(statusCode.value(), erro, mensagem));
    }

    // ---------- 500 ----------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> tratarInesperado(Exception ex) {
        log.error("Erro inesperado", ex);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno no servidor. Tente novamente mais tarde.", null);
    }

    private ResponseEntity<Object> resposta(HttpStatus status, String mensagem, Map<String, String> campos) {
        ApiError corpo = campos == null
                ? ApiError.of(status.value(), status.getReasonPhrase(), mensagem)
                : ApiError.of(status.value(), status.getReasonPhrase(), mensagem, campos);
        return ResponseEntity.status(status).body(corpo);
    }
}
