package br.com.alura.challenge_LiterAlura.dto;

import br.com.alura.challenge_LiterAlura.model.Fonte;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** Só diz qual é o livro. Título e autores são buscados na fonte pelo servidor. */
public record LivroRequest(
        @NotNull(message = "Informe a fonte do livro") Fonte fonte,
        @NotNull(message = "Informe o código do livro")
        @Pattern(regexp = "[A-Za-z0-9]{1,40}", message = "Código de livro inválido") String codigo
) {
}
