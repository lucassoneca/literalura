package br.com.alura.challenge_LiterAlura.client;

import com.fasterxml.jackson.databind.JsonNode;
import br.com.alura.challenge_LiterAlura.dto.AutorEncontrado;
import br.com.alura.challenge_LiterAlura.dto.LivroEncontrado;
import br.com.alura.challenge_LiterAlura.model.Fonte;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Livros do Projeto Gutenberg. É a fonte principal. */
@Component
@Order(1)
public class GutendexClient implements FonteDeLivros {

    private final ConsumoApi consumo;
    private final String enderecoBase;

    public GutendexClient(ConsumoApi consumo, @Value("${gutendex.url}") String enderecoBase) {
        this.consumo = consumo;
        this.enderecoBase = enderecoBase;
    }

    @Override
    public Fonte getFonte() {
        return Fonte.GUTENDEX;
    }

    @Override
    public List<LivroEncontrado> buscarPorTitulo(String titulo) {
        return consultar("search", titulo);
    }

    @Override
    public Optional<LivroEncontrado> buscarPorCodigo(String codigo) {
        return consultar("ids", codigo).stream().findFirst();
    }

    private List<LivroEncontrado> consultar(String parametro, String valor) {
        JsonNode json = consumo.obterDados(UriComponentsBuilder.fromUriString(enderecoBase)
                .path("/books/").queryParam(parametro, "{valor}").encode().build(valor));
        List<LivroEncontrado> livros = new ArrayList<>();
        json.path("results").forEach(livro -> livros.add(converter(livro)));
        return livros;
    }

    private LivroEncontrado converter(JsonNode livro) {
        List<AutorEncontrado> autores = new ArrayList<>();
        livro.path("authors").forEach(autor -> autores.add(new AutorEncontrado(
                autor.path("name").asText(), ano(autor.get("birth_year")), ano(autor.get("death_year")))));
        List<String> idiomas = new ArrayList<>();
        livro.path("languages").forEach(idioma -> idiomas.add(idioma.asText()));
        return new LivroEncontrado(Fonte.GUTENDEX, livro.path("id").asText(), livro.path("title").asText(),
                autores, idiomas, livro.path("download_count").asInt());
    }

    private Integer ano(JsonNode valor) {
        return valor == null || valor.isNull() ? null : valor.asInt();
    }
}
