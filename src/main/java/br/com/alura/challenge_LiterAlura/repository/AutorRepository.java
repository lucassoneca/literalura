package br.com.alura.challenge_LiterAlura.repository;

import br.com.alura.challenge_LiterAlura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {

    Optional<Autor> findByNome(String nome);

    @Query("SELECT DISTINCT a FROM Autor a LEFT JOIN FETCH a.livros ORDER BY a.anoNascimento NULLS LAST, a.nome")
    List<Autor> listar();

    /** Sem data de morte, considera vivo por até 110 anos depois do nascimento. */
    @Query("""
            SELECT DISTINCT a FROM Autor a LEFT JOIN FETCH a.livros
            WHERE a.anoNascimento <= :ano
              AND (a.anoFalecimento >= :ano
                   OR (a.anoFalecimento IS NULL AND a.anoNascimento >= :ano - 110))
            ORDER BY a.anoNascimento, a.nome
            """)
    List<Autor> listarVivosEm(Integer ano);

    @Query("DELETE FROM Autor a WHERE a.livros IS EMPTY")
    @Modifying
    void apagarSemLivros();
}
