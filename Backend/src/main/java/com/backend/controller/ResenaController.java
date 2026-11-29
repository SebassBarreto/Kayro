package com.backend.controller;

import com.backend.model.Resena;
import com.backend.repository.ResenaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/resenas")
public class ResenaController {

    private final ResenaRepository repo;

    public ResenaController(ResenaRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Resena> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resena> obtener(@PathVariable int id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada"));
    }

    // F2 — publicar reseña validando unicidad usuario/contenido
    @PostMapping
    public ResponseEntity<Resena> crear(@RequestBody Resena resena) {
        validar(resena);
        if (repo.existsByUsuarioAndContenido(resena.getIdUsuario(), resena.getIdContenido())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El usuario ya publicó una reseña para esta obra (RN-04)");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(resena));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Resena> actualizar(@PathVariable int id, @RequestBody Resena resena) {
        Resena existente = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada"));
        validar(resena);
        existente.setCalificacion(resena.getCalificacion());
        existente.setComentario(resena.getComentario());
        repo.update(existente);
        return ResponseEntity.ok(existente);
    }

    // F3 — eliminar reseña y registrar auditoría en la misma transacción
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable int id) {
        Resena resena = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada"));
        repo.registrarAuditoria(resena.getIdResena(), resena.getIdUsuario());
        repo.delete(id);
        return ResponseEntity.ok(Map.of("mensaje", "Reseña eliminada y auditoría registrada"));
    }

    private void validar(Resena r) {
        if (r.getCalificacion() < 1 || r.getCalificacion() > 5)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La calificación debe estar entre 1 y 5 (RN-03)");
    }
}
