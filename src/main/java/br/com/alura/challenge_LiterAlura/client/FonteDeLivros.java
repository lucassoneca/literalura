package br.com.alura.challenge_LiterAlura.client;

import br.com.alura.challenge_LiterAlura.dto.LivroEncontrado;
import br.com.alura.challenge_LiterAlura.model.Fonte;

import java.util.List;
import java.util.Optional;

/** Contrato de uma fonte de livros. Para usar uma API nova, crie outra classe que implemente esta interface. */
public interface FonteDeLivros {

    Fonte getFonte();

    List<LivroEncontrado> buscarPorTitulo(String titulo);

    Optional<LivroEncontrado> buscarPorCodigo(String codigo);
}
