package br.com.alura.challenge_LiterAlura.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import br.com.alura.challenge_LiterAlura.exception.ServicoExternoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Faz a requisição e devolve o JSON. Nunca espera mais que o tempo limite. */
@Component
public class ConsumoApi {

    private final HttpClient client;
    private final ObjectMapper mapper;
    private final Duration tempoLimite;

    public ConsumoApi(ObjectMapper mapper, @Value("${fontes.tempo-limite}") Duration tempoLimite) {
        this.mapper = mapper;
        this.tempoLimite = tempoLimite;
        this.client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(tempoLimite)
                .build();
    }

    public JsonNode obterDados(URI endereco) {
        HttpRequest request = HttpRequest.newBuilder(endereco)
                .header("User-Agent", "LiterAlura (projeto de estudo)")
                .timeout(tempoLimite)
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException(endereco.getHost() + " respondeu com status " + response.statusCode());
            }
            return mapper.readTree(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw falha(e);
        } catch (IOException e) {
            throw falha(e);
        }
    }

    private ServicoExternoException falha(Exception causa) {
        return new ServicoExternoException("O catálogo de livros não respondeu. Tente de novo em instantes.", causa);
    }
}
