package br.com.alura.challenge_LiterAlura.dto;

import br.com.alura.challenge_LiterAlura.model.Fonte;

import java.util.List;

public record ResultadoBusca(Fonte fonte, List<LivroEncontrado> livros) {
}
