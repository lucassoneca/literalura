package br.com.alura.challenge_LiterAlura.exception;

/** O que foi pedido não existe. Vira resposta 404. */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
