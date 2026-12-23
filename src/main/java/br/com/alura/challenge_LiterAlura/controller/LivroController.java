package br.com.alura.challenge_LiterAlura.controller;

import br.com.alura.challenge_LiterAlura.dto.LivroRequest;
import br.com.alura.challenge_LiterAlura.dto.LivroResponse;
import br.com.alura.challenge_LiterAlura.service.LivroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@Tag(name = "Livros da estante")
@RestController
@RequestMapping("/api/livros")
public class LivroController {

    private final LivroService service;

    public LivroController(LivroService service) {
        this.service = service;
    }

    @Operation(summary = "Listar os livros, com filtro por texto e idioma")
    @GetMapping
    public ResponseEntity<List<LivroResponse>> listar(@RequestParam(defaultValue = "") String texto,
                                                      @RequestParam(defaultValue = "") String idioma) {
        return ResponseEntity.ok(service.listar(texto, idioma));
    }

    @Operation(summary = "Listar os idiomas que existem na estante")
    @GetMapping("/idiomas")
    public ResponseEntity<List<String>> listarIdiomas() {
        return ResponseEntity.ok(service.listarIdiomas());
    }

    @Operation(summary = "Ver um livro")
    @GetMapping("/{id}")
    public ResponseEntity<LivroResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @Operation(summary = "Colocar na estante um livro do catálogo")
    @PostMapping
    public ResponseEntity<LivroResponse> adicionar(@RequestBody @Valid LivroRequest dto) {
        LivroResponse livro = service.adicionar(dto);
        return ResponseEntity.created(URI.create("/api/livros/" + livro.id())).body(livro);
    }

    @Operation(summary = "Tirar um livro da estante")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
