package br.com.alura.challenge_LiterAlura.dto;

import br.com.alura.challenge_LiterAlura.model.Autor;
import br.com.alura.challenge_LiterAlura.model.Livro;

import java.util.List;

public record AutorResponse(Long id, String nome, Integer anoNascimento, Integer anoFalecimento,
                            List<String> livros) {

    public AutorResponse(Autor autor) {
        this(autor.getId(), autor.getNome(), autor.getAnoNascimento(), autor.getAnoFalecimento(),
                autor.getLivros().stream().map(Livro::getTitulo).sorted().toList());
    }
}
