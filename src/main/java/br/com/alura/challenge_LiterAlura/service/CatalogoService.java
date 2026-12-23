package br.com.alura.challenge_LiterAlura.service;

import br.com.alura.challenge_LiterAlura.client.FonteDeLivros;
import br.com.alura.challenge_LiterAlura.dto.LivroEncontrado;
import br.com.alura.challenge_LiterAlura.dto.LivroRequest;
import br.com.alura.challenge_LiterAlura.dto.ResultadoBusca;
import br.com.alura.challenge_LiterAlura.exception.RecursoNaoEncontradoException;
import br.com.alura.challenge_LiterAlura.exception.RegraDeNegocioException;
import br.com.alura.challenge_LiterAlura.exception.ServicoExternoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/** Busca livros nas APIs externas. Se uma fonte falhar, tenta a próxima. */
@Service
public class CatalogoService {

    private static final Logger log = LoggerFactory.getLogger(CatalogoService.class);

    private final List<FonteDeLivros> fontes;

    public CatalogoService(List<FonteDeLivros> fontes) {
        this.fontes = fontes;
    }

    public ResultadoBusca buscarPorTitulo(String titulo) {
        if (titulo.trim().length() < 2) {
            throw new RegraDeNegocioException("Digite pelo menos 2 letras do título.");
        }
        ServicoExternoException ultimaFalha = null;
        for (FonteDeLivros fonte : fontes) {
            try {
                return new ResultadoBusca(fonte.getFonte(), fonte.buscarPorTitulo(titulo.trim()));
            } catch (ServicoExternoException e) {
                log.warn("{} falhou, tentando a próxima fonte: {}", fonte.getFonte(), e.getCause().toString());
                ultimaFalha = e;
            }
        }
        throw ultimaFalha;
    }

    public LivroEncontrado buscarPorCodigo(LivroRequest dto) {
        return fontes.stream()
                .filter(fonte -> fonte.getFonte() == dto.fonte())
                .findFirst()
                .flatMap(fonte -> fonte.buscarPorCodigo(dto.codigo()))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro não encontrado no catálogo."));
    }
}
