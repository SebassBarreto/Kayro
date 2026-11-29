package com.backend.controller;

import com.backend.model.Genero;
import com.backend.repository.GeneroRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/generos")
public class GeneroController {

    private final GeneroRepository repo;

    public GeneroController(GeneroRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Genero> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Genero> obtener(@PathVariable int id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Género no encontrado"));
    }

    @PostMapping
    public ResponseEntity<Genero> crear(@RequestBody Genero genero) {
        if (genero.getNombreGenero() == null || genero.getNombreGenero().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre del género es obligatorio");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(genero));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Genero> actualizar(@PathVariable int id, @RequestBody Genero genero) {
        repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Género no encontrado"));
        genero.setIdGenero(id);
        repo.update(genero);
        return ResponseEntity.ok(genero);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Género no encontrado"));
        repo.delete(id);
        return ResponseEntity.noContent().build();
    }
}
