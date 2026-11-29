package com.backend.controller;

import com.backend.model.Director;
import com.backend.repository.DirectorRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/directores")
public class DirectorController {

    private final DirectorRepository repo;

    public DirectorController(DirectorRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Director> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Director> obtener(@PathVariable int id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Director no encontrado"));
    }

    @PostMapping
    public ResponseEntity<Director> crear(@RequestBody Director director) {
        if (director.getNombreDirector() == null || director.getNombreDirector().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre del director es obligatorio");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(director));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Director> actualizar(@PathVariable int id, @RequestBody Director director) {
        repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Director no encontrado"));
        director.setIdDirector(id);
        repo.update(director);
        return ResponseEntity.ok(director);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Director no encontrado"));
        repo.delete(id);
        return ResponseEntity.noContent().build();
    }
}
