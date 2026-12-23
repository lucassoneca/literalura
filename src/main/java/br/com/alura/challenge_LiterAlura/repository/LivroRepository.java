package br.com.alura.challenge_LiterAlura.repository;

import br.com.alura.challenge_LiterAlura.model.Fonte;
import br.com.alura.challenge_LiterAlura.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    boolean existsByFonteAndCodigo(Fonte fonte, String codigo);

    /** Filtros vazios são ignorados. O texto procura no título e no nome do autor. */
    @Query("""
            SELECT DISTINCT l FROM Livro l LEFT JOIN l.autores a
            WHERE (:texto = '' OR LOWER(l.titulo) LIKE CONCAT('%', :texto, '%')
                               OR LOWER(a.nome) LIKE CONCAT('%', :texto, '%'))
              AND (:idioma = '' OR :idioma MEMBER OF l.idiomas)
            ORDER BY l.id
            """)
    List<Livro> buscar(String texto, String idioma);

    @Query("SELECT DISTINCT i FROM Livro l JOIN l.idiomas i ORDER BY i")
    List<String> listarIdiomas();
}
