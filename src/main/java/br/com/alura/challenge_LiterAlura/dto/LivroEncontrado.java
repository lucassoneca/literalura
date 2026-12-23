package br.com.alura.challenge_LiterAlura.dto;

import br.com.alura.challenge_LiterAlura.model.Fonte;

import java.util.List;

/** Livro de uma API externa, ainda fora da estante. */
public record LivroEncontrado(Fonte fonte, String codigo, String titulo, List<AutorEncontrado> autores,
                              List<String> idiomas, Integer downloads) {
}
