package com.backend.controller;

import com.backend.model.ListaReproduccion;
import com.backend.repository.ListaReproduccionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/listas")
public class ListaReproduccionController {

    private final ListaReproduccionRepository repo;

    public ListaReproduccionController(ListaReproduccionRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<ListaReproduccion> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtener(@PathVariable int id) {
        ListaReproduccion lista = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lista no encontrada"));
        return ResponseEntity.ok(Map.of(
                "idLista", lista.getIdLista(),
                "idUsuario", lista.getIdUsuario(),
                "nombre", lista.getNombre(),
                "descripcion", lista.getDescripcion() != null ? lista.getDescripcion() : "",
                "fechaCreacion", lista.getFechaCreacion(),
                "contenidosIds", repo.findContenidoIds(id)
        ));
    }

    @PostMapping
    public ResponseEntity<ListaReproduccion> crear(@RequestBody ListaReproduccion lista) {
        if (lista.getNombre() == null || lista.getNombre().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de la lista es obligatorio");
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(lista));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ListaReproduccion> actualizar(@PathVariable int id, @RequestBody ListaReproduccion lista) {
        repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lista no encontrada"));
        if (lista.getNombre() == null || lista.getNombre().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de la lista es obligatorio");
        lista.setIdLista(id);
        repo.update(lista);
        return ResponseEntity.ok(lista);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lista no encontrada"));
        repo.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---- contenidos de la lista ----

    @PostMapping("/{id}/contenidos/{idContenido}")
    public ResponseEntity<Map<String, String>> agregarContenido(
            @PathVariable int id, @PathVariable int idContenido) {
        repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lista no encontrada"));
        if (repo.existsContenidoEnLista(id, idContenido))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La obra ya está en esta lista");
        repo.agregarContenido(id, idContenido);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Obra agregada a la lista"));
    }

    @DeleteMapping("/{id}/contenidos/{idContenido}")
    public ResponseEntity<Void> quitarContenido(
            @PathVariable int id, @PathVariable int idContenido) {
        repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lista no encontrada"));
        boolean quitado = repo.quitarContenido(id, idContenido);
        if (!quitado)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La obra no está en esta lista");
        return ResponseEntity.noContent().build();
    }
}
