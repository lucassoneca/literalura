package br.com.alura.challenge_LiterAlura.dto;

import br.com.alura.challenge_LiterAlura.model.Fonte;
import br.com.alura.challenge_LiterAlura.model.Livro;

import java.util.List;

public record LivroResponse(Long id, String titulo, List<AutorEncontrado> autores, List<String> idiomas,
                            Integer downloads, Fonte fonte, String codigo, String link) {

    public LivroResponse(Livro livro) {
        this(livro.getId(), livro.getTitulo(),
                livro.getAutores().stream()
                        .map(a -> new AutorEncontrado(a.getNome(), a.getAnoNascimento(), a.getAnoFalecimento()))
                        .toList(),
                livro.getIdiomas().stream().sorted().toList(),
                livro.getDownloads(), livro.getFonte(), livro.getCodigo(), linkPara(livro));
    }

    private static String linkPara(Livro livro) {
        return switch (livro.getFonte()) {
            case GUTENDEX -> "https://www.gutenberg.org/ebooks/" + livro.getCodigo();
            case OPEN_LIBRARY -> "https://openlibrary.org/works/" + livro.getCodigo();
        };
    }
}
