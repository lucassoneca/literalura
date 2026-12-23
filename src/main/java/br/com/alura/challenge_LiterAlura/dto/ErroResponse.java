package br.com.alura.challenge_LiterAlura.dto;

import java.time.Instant;

/** Formato único de todos os erros da API. */
public record ErroResponse(int status, String mensagem, String caminho, Instant momento) {
}
