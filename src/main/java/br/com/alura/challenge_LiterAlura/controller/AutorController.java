package br.com.alura.challenge_LiterAlura.controller;

import br.com.alura.challenge_LiterAlura.dto.AutorResponse;
import br.com.alura.challenge_LiterAlura.service.LivroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Autores")
@RestController
@RequestMapping("/api/autores")
public class AutorController {

    private final LivroService service;

    public AutorController(LivroService service) {
        this.service = service;
    }

    @Operation(summary = "Listar autores. Com vivosEm, só os que estavam vivos naquele ano")
    @GetMapping
    public ResponseEntity<List<AutorResponse>> listar(@RequestParam(required = false) Integer vivosEm) {
        return ResponseEntity.ok(service.listarAutores(vivosEm));
    }
}
