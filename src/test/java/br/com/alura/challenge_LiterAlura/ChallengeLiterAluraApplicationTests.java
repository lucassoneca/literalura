package br.com.alura.challenge_LiterAlura;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Testa a API inteira com fontes de mentira, sem depender da internet. Cada teste desfaz o que gravou. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ChallengeLiterAluraApplicationTests {

    private static HttpServer servidor;
    private static volatile boolean gutendexNoAr;
    private static volatile boolean openLibraryNoAr;

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void apontarParaFontesFalsas(DynamicPropertyRegistry registry) throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        rota("/gutendex/books/", """
                {"results":[{"id":1260,"title":"Quincas Borba","languages":["pt"],"download_count":900,
                 "authors":[{"name":"Assis, Machado de","birth_year":1839,"death_year":1908}]},
                 {"id":1261,"title":"Livro anônimo","languages":["pt"],"download_count":1,"authors":[]}]}""");
        rota("/openlibrary/search.json", """
                {"docs":[{"key":"/works/OL1W","title":"Senhora","author_key":["OL9A"],
                 "author_name":["José de Alencar"],"language":["por","xxx"]}]}""");
        rota("/openlibrary/authors/OL9A.json",
                "{\"name\":\"José de Alencar\",\"birth_date\":\"1 May 1829\",\"death_date\":\"12 December 1877\"}");
        servidor.start();
        String endereco = "http://localhost:" + servidor.getAddress().getPort();
        registry.add("gutendex.url", () -> endereco + "/gutendex");
        registry.add("openlibrary.url", () -> endereco + "/openlibrary");
    }

    private static void rota(String caminho, String corpo) {
        servidor.createContext(caminho, troca -> {
            boolean noAr = caminho.startsWith("/gutendex") ? gutendexNoAr : openLibraryNoAr;
            byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
            troca.sendResponseHeaders(noAr ? 200 : 503, bytes.length);
            troca.getResponseBody().write(bytes);
            troca.close();
        });
    }

    @AfterAll
    static void desligar() {
        servidor.stop(0);
    }

    @BeforeEach
    void ligarFontes() {
        gutendexNoAr = true;
        openLibraryNoAr = true;
    }

    @Test
    void filtraAEstante() throws Exception {
        mvc.perform(get("/api/livros")).andExpect(jsonPath("$.length()").value(12));
        mvc.perform(get("/api/livros?idioma=pt")).andExpect(jsonPath("$.length()").value(3));
        mvc.perform(get("/api/livros?texto=machado")).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/livros?texto=DRACULA&idioma=en"))
                .andExpect(jsonPath("$[0].link").value("https://www.gutenberg.org/ebooks/345"));
        mvc.perform(get("/api/livros/idiomas")).andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void autoresVivosNaoIncluiQuemNasceuDepoisNemQuemMorreuAntes() throws Exception {
        mvc.perform(get("/api/autores?vivosEm=1850")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nome").value(hasItem("Machado de Assis")))
                .andExpect(jsonPath("$[*].nome").value(not(hasItem("Jane Austen"))))
                .andExpect(jsonPath("$[*].nome").value(not(hasItem("Franz Kafka"))));
        mvc.perform(get("/api/autores")).andExpect(jsonPath("$.length()").value(11));
        mvc.perform(get("/api/autores?vivosEm=abc")).andExpect(status().isBadRequest());
    }

    @Test
    void adicionaLivroReaproveitandoOAutor() throws Exception {
        adicionar("GUTENDEX", "1260").andExpect(status().isCreated())
                .andExpect(jsonPath("$.autores[0].nome").value("Machado de Assis"));
        mvc.perform(get("/api/autores")).andExpect(jsonPath("$.length()").value(11));
        adicionar("GUTENDEX", "1260").andExpect(status().isUnprocessableEntity());
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED) // cada pedido precisa da própria transação
    void pedidosSimultaneosNaoDuplicamNemDaoErro() throws Exception {
        List<Integer> status;
        try (ExecutorService threads = Executors.newFixedThreadPool(8)) {
            Callable<Integer> pedido = () -> adicionar("OPEN_LIBRARY", "OL1W").andReturn().getResponse().getStatus();
            status = threads.invokeAll(Collections.nCopies(8, pedido)).stream().map(Future::resultNow).sorted().toList();
        }
        String id = mvc.perform(get("/api/livros?texto=alencar")).andExpect(jsonPath("$.length()").value(1))
                .andReturn().getResponse().getContentAsString().replaceAll(".*?\"id\":(\\d+).*", "$1");
        mvc.perform(delete("/api/livros/" + id)).andExpect(status().isNoContent());
        assertEquals(List.of(201, 422, 422, 422, 422, 422, 422, 422), status);
    }

    @Test
    void usaAOpenLibraryQuandoAGutendexCai() throws Exception {
        mvc.perform(get("/api/catalogo?titulo=quincas")).andExpect(jsonPath("$.fonte").value("GUTENDEX"));
        gutendexNoAr = false;
        mvc.perform(get("/api/catalogo?titulo=senhora")).andExpect(status().isOk())
                .andExpect(jsonPath("$.fonte").value("OPEN_LIBRARY"))
                .andExpect(jsonPath("$.livros[0].codigo").value("OL1W"))
                .andExpect(jsonPath("$.livros[0].idiomas.length()").value(1));
        adicionar("OPEN_LIBRARY", "OL1W").andExpect(status().isCreated())
                .andExpect(jsonPath("$.autores[0].anoNascimento").value(1829))
                .andExpect(jsonPath("$.autores[0].anoFalecimento").value(1877));
    }

    @Test
    void avisaQuandoTodasAsFontesCaem() throws Exception {
        gutendexNoAr = false;
        openLibraryNoAr = false;
        mvc.perform(get("/api/catalogo?titulo=senhora")).andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
    }

    @Test
    void removerOUltimoLivroTambemRemoveOAutor() throws Exception {
        String id = mvc.perform(get("/api/livros?texto=dracula")).andReturn().getResponse().getContentAsString()
                .replaceAll(".*?\"id\":(\\d+).*", "$1");
        mvc.perform(delete("/api/livros/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/livros/" + id)).andExpect(status().isNotFound());
        mvc.perform(get("/api/autores")).andExpect(jsonPath("$[*].nome").value(not(hasItem("Bram Stoker"))));
    }

    @Test
    void recusaPedidosInvalidos() throws Exception {
        mvc.perform(get("/api/catalogo?titulo=a")).andExpect(status().isUnprocessableEntity());
        mvc.perform(get("/api/catalogo")).andExpect(status().isBadRequest());
        adicionar("GUTENDEX", "../x").andExpect(status().isBadRequest());
        adicionar("OUTRA", "1").andExpect(status().isBadRequest());
    }

    private ResultActions adicionar(String fonte, String codigo) throws Exception {
        return mvc.perform(post("/api/livros").contentType(MediaType.APPLICATION_JSON)
                .content("{\"fonte\":\"" + fonte + "\",\"codigo\":\"" + codigo + "\"}"));
    }
}
