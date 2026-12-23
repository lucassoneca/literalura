package br.com.alura.challenge_LiterAlura.exception;

import br.com.alura.challenge_LiterAlura.dto.ErroResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.stream.Collectors;

/** Transforma qualquer erro em uma resposta JSON com mensagem que a tela pode mostrar. */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Object> naoEncontrado(RecursoNaoEncontradoException e, WebRequest request) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage(), request);
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<Object> regraDeNegocio(RegraDeNegocioException e, WebRequest request) {
        return responder(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage(), request);
    }

    @ExceptionHandler(ServicoExternoException.class)
    public ResponseEntity<Object> servicoExterno(ServicoExternoException e, WebRequest request) {
        log.warn("Serviço externo falhou em {}: {}", caminho(request), e.getMessage(), e.getCause());
        return responder(HttpStatus.BAD_GATEWAY, e.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> inesperado(Exception e, WebRequest request) {
        log.error("Erro inesperado em {}", caminho(request), e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno. Tente de novo em instantes.", request);
    }

    /** Campos inválidos de um @Valid: junta as mensagens de cada campo. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String mensagem = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining(". "));
        return responder(status, mensagem, request);
    }

    /** Demais erros do Spring: rota inexistente, método errado, JSON malformado, número inválido. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception e, Object corpo, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String mensagem = switch (status.value()) {
            case 400 -> "Pedido inválido. Confira os dados enviados.";
            case 404 -> "Endereço não encontrado.";
            case 405 -> "Este endereço não aceita esse tipo de pedido.";
            default -> "Não foi possível atender ao pedido.";
        };
        return responder(status, mensagem, request);
    }

    private ResponseEntity<Object> responder(HttpStatusCode status, String mensagem, WebRequest request) {
        return ResponseEntity.status(status)
                .body(new ErroResponse(status.value(), mensagem, caminho(request), Instant.now()));
    }

    private String caminho(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }
}
