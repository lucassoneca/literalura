package br.com.alura.challenge_LiterAlura.controller;

import br.com.alura.challenge_LiterAlura.dto.ResultadoBusca;
import br.com.alura.challenge_LiterAlura.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Catálogo externo")
@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @Operation(summary = "Procurar livros na Gutendex ou, se ela falhar, na Open Library")
    @GetMapping
    public ResponseEntity<ResultadoBusca> buscar(@RequestParam String titulo) {
        return ResponseEntity.ok(service.buscarPorTitulo(titulo));
    }
}
