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
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reserva para quando a Gutendex está fora do ar. */
@Component
@Order(2)
public class OpenLibraryClient implements FonteDeLivros {

    private static final String CAMPOS = "key,title,author_key,author_name,language";
    private static final Pattern ANO = Pattern.compile("\\b\\d{4}\\b");

    // A Open Library usa siglas de 3 letras; o resto do sistema usa 2. Outros idiomas são ignorados.
    private static final Map<String, String> IDIOMAS = Map.of(
            "por", "pt", "eng", "en", "spa", "es", "fre", "fr", "ger", "de", "ita", "it");

    private final ConsumoApi consumo;
    private final String enderecoBase;

    public OpenLibraryClient(ConsumoApi consumo, @Value("${openlibrary.url}") String enderecoBase) {
        this.consumo = consumo;
        this.enderecoBase = enderecoBase;
    }

    @Override
    public Fonte getFonte() {
        return Fonte.OPEN_LIBRARY;
    }

    /** A busca não traz as datas dos autores. Elas são buscadas só quando o livro vai para a estante. */
    @Override
    public List<LivroEncontrado> buscarPorTitulo(String titulo) {
        List<LivroEncontrado> livros = new ArrayList<>();
        consultar("title", titulo).forEach(livro -> {
            List<AutorEncontrado> autores = new ArrayList<>();
            livro.path("author_name").forEach(nome -> autores.add(new AutorEncontrado(nome.asText(), null, null)));
            livros.add(converter(livro, autores));
        });
        return livros;
    }

    @Override
    public Optional<LivroEncontrado> buscarPorCodigo(String codigo) {
        JsonNode livro = consultar("q", "key:/works/" + codigo).path(0);
        if (livro.isMissingNode()) return Optional.empty();
        List<AutorEncontrado> autores = new ArrayList<>();
        livro.path("author_key").forEach(chave -> autores.add(buscarAutor(chave.asText())));
        return Optional.of(converter(livro, autores));
    }

    private JsonNode consultar(String parametro, String valor) {
        return consumo.obterDados(UriComponentsBuilder.fromUriString(enderecoBase).path("/search.json")
                .queryParam(parametro, "{valor}").queryParam("fields", CAMPOS).queryParam("limit", 20)
                .encode().build(valor)).path("docs");
    }

    private AutorEncontrado buscarAutor(String chave) {
        JsonNode autor = consumo.obterDados(UriComponentsBuilder.fromUriString(enderecoBase)
                .pathSegment("authors", chave + ".json").build().toUri());
        return new AutorEncontrado(autor.path("name").asText(),
                ano(autor.path("birth_date").asText()), ano(autor.path("death_date").asText()));
    }

    private LivroEncontrado converter(JsonNode livro, List<AutorEncontrado> autores) {
        List<String> siglas = new ArrayList<>();
        livro.path("language").forEach(idioma -> siglas.add(IDIOMAS.get(idioma.asText())));
        String codigo = livro.path("key").asText().replace("/works/", "");
        return new LivroEncontrado(Fonte.OPEN_LIBRARY, codigo, livro.path("title").asText(), autores,
                siglas.stream().filter(Objects::nonNull).toList(), null);
    }

    /** As datas são texto livre, como "21 June 1839". */
    private Integer ano(String data) {
        Matcher matcher = ANO.matcher(data);
        return matcher.find() ? Integer.valueOf(matcher.group()) : null;
    }
}
