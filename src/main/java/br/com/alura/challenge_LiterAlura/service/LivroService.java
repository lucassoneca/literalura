package br.com.alura.challenge_LiterAlura.service;

import br.com.alura.challenge_LiterAlura.dto.AutorEncontrado;
import br.com.alura.challenge_LiterAlura.dto.AutorResponse;
import br.com.alura.challenge_LiterAlura.dto.LivroEncontrado;
import br.com.alura.challenge_LiterAlura.dto.LivroRequest;
import br.com.alura.challenge_LiterAlura.dto.LivroResponse;
import br.com.alura.challenge_LiterAlura.exception.RecursoNaoEncontradoException;
import br.com.alura.challenge_LiterAlura.exception.RegraDeNegocioException;
import br.com.alura.challenge_LiterAlura.model.Autor;
import br.com.alura.challenge_LiterAlura.model.Livro;
import br.com.alura.challenge_LiterAlura.repository.AutorRepository;
import br.com.alura.challenge_LiterAlura.repository.LivroRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

/** Os livros da estante e seus autores. */
@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final AutorRepository autorRepository;
    private final CatalogoService catalogo;
    private final TransactionTemplate transacao;

    public LivroService(LivroRepository livroRepository, AutorRepository autorRepository,
                        CatalogoService catalogo, TransactionTemplate transacao) {
        this.livroRepository = livroRepository;
        this.autorRepository = autorRepository;
        this.catalogo = catalogo;
        this.transacao = transacao;
    }

    @Transactional(readOnly = true)
    public List<LivroResponse> listar(String texto, String idioma) {
        return livroRepository.buscar(texto.trim().toLowerCase(), idioma).stream().map(LivroResponse::new).toList();
    }

    public List<String> listarIdiomas() {
        return livroRepository.listarIdiomas();
    }

    @Transactional(readOnly = true)
    public LivroResponse buscar(Long id) {
        return new LivroResponse(buscarPorId(id));
    }

    /** A consulta ao catálogo pode demorar, por isso acontece antes de abrir a transação. */
    public LivroResponse adicionar(LivroRequest dto) {
        recusarRepetido(dto);
        LivroEncontrado dados = catalogo.buscarPorCodigo(dto);
        try {
            return transacao.execute(status -> salvar(dto, dados));
        } catch (DataIntegrityViolationException e) {
            // Outra pessoa gravou o mesmo livro ou autor neste instante. Na segunda vez ele já é encontrado.
            return transacao.execute(status -> salvar(dto, dados));
        }
    }

    private LivroResponse salvar(LivroRequest dto, LivroEncontrado dados) {
        recusarRepetido(dto);
        Livro livro = new Livro(dados.titulo(), dados.fonte(), dados.codigo(), dados.downloads(),
                dados.autores().stream().map(this::obterAutor).collect(Collectors.toCollection(LinkedHashSet::new)),
                new LinkedHashSet<>(dados.idiomas()));
        return new LivroResponse(livroRepository.saveAndFlush(livro));
    }

    private void recusarRepetido(LivroRequest dto) {
        if (livroRepository.existsByFonteAndCodigo(dto.fonte(), dto.codigo())) {
            throw new RegraDeNegocioException("Este livro já está na estante.");
        }
    }

    @Transactional
    public void remover(Long id) {
        livroRepository.delete(buscarPorId(id));
        livroRepository.flush();
        autorRepository.apagarSemLivros();
    }

    @Transactional(readOnly = true)
    public List<AutorResponse> listarAutores(Integer vivosEm) {
        List<Autor> autores = vivosEm == null ? autorRepository.listar() : autorRepository.listarVivosEm(vivosEm);
        return autores.stream().map(AutorResponse::new).toList();
    }

    /** Reaproveita o autor que já existe, para dois livros dele não criarem dois cadastros. */
    private Autor obterAutor(AutorEncontrado dados) {
        return autorRepository.findByNome(dados.nome()).orElseGet(() -> autorRepository.save(
                new Autor(dados.nome(), dados.anoNascimento(), dados.anoFalecimento())));
    }

    private Livro buscarPorId(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Este livro não está na estante."));
    }
}
