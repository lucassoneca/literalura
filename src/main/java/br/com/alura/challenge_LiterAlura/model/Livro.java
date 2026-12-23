package br.com.alura.challenge_LiterAlura.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "livros")
@Getter
@NoArgsConstructor
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    // Fonte + código identificam o livro: dois livros diferentes podem ter o mesmo título
    @Enumerated(EnumType.STRING)
    private Fonte fonte;
    private String codigo;

    private Integer downloads;

    // muitos livros para muitos autores
    @ManyToMany
    @JoinTable(name = "livro_autor",
            joinColumns = @JoinColumn(name = "livro_id"),
            inverseJoinColumns = @JoinColumn(name = "autor_id"))
    private Set<Autor> autores = new LinkedHashSet<>();

    @ElementCollection
    @CollectionTable(name = "livro_idiomas", joinColumns = @JoinColumn(name = "livro_id"))
    @Column(name = "idioma")
    private Set<String> idiomas = new LinkedHashSet<>();

    public Livro(String titulo, Fonte fonte, String codigo, Integer downloads,
                 Set<Autor> autores, Set<String> idiomas) {
        this.titulo = titulo;
        this.fonte = fonte;
        this.codigo = codigo;
        this.downloads = downloads;
        this.autores = autores;
        this.idiomas = idiomas;
    }
}
