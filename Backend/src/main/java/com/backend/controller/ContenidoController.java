package com.backend.controller;

import com.backend.model.Contenido;
import com.backend.repository.ContenidoRepository;
import com.backend.repository.ResenaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/contenidos")
public class ContenidoController {

    private final ContenidoRepository contenidoRepo;

    public ContenidoController(ContenidoRepository contenidoRepo) {
        this.contenidoRepo = contenidoRepo;
    }

    @GetMapping
    public List<Map<String, Object>> listar() {
        return contenidoRepo.findAll().stream().map(this::enriquecer).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtener(@PathVariable int id) {
        Contenido c = contenidoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contenido no encontrado"));
        return ResponseEntity.ok(enriquecer(c));
    }

    // F1 — crear contenido con géneros y directores en una sola transacción
    @PostMapping
    @Transactional
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Map<String, Object> body) {
        Contenido c = extraerContenido(body);
        validar(c);
        contenidoRepo.save(c);

        List<Integer> generosIds = extraerIds(body, "generosIds");
        List<Integer> directoresIds = extraerIds(body, "directoresIds");
        for (int idGenero : generosIds) contenidoRepo.insertGenero(c.getIdContenido(), idGenero);
        for (int idDirector : directoresIds) contenidoRepo.insertDirector(c.getIdContenido(), idDirector);

        return ResponseEntity.status(HttpStatus.CREATED).body(enriquecer(c));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable int id, @RequestBody Map<String, Object> body) {
        contenidoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contenido no encontrado"));
        Contenido c = extraerContenido(body);
        validar(c);
        c.setIdContenido(id);
        contenidoRepo.update(c);

        if (body.containsKey("generosIds")) {
            contenidoRepo.deleteGeneros(id);
            for (int idGenero : extraerIds(body, "generosIds"))
                contenidoRepo.insertGenero(id, idGenero);
        }
        if (body.containsKey("directoresIds")) {
            contenidoRepo.deleteDirectores(id);
            for (int idDirector : extraerIds(body, "directoresIds"))
                contenidoRepo.insertDirector(id, idDirector);
        }
        return ResponseEntity.ok(enriquecer(c));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        contenidoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contenido no encontrado"));
        contenidoRepo.delete(id);
        return ResponseEntity.noContent().build();
    }

    // F5 — búsqueda dinámica
    @GetMapping("/buscar")
    public List<Contenido> buscar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Integer genero,
            @RequestParam(required = false) Integer director,
            @RequestParam(required = false) Integer anio) {
        return contenidoRepo.buscar(titulo, tipo, genero, director, anio);
    }

    // R3 — subconsulta: obras con duración superior al promedio
    @GetMapping("/duracion-mayor-promedio")
    public List<Contenido> duracionMayorPromedio() {
        return contenidoRepo.findConDuracionMayorAlPromedio();
    }

    // R3 — subconsulta NOT IN: obras sin ninguna reseña
    @GetMapping("/sin-resenas")
    public List<Contenido> sinResenas() {
        return contenidoRepo.findSinResenas();
    }

    // ---- helpers ----

    private Map<String, Object> enriquecer(Contenido c) {
        return Map.of(
                "idContenido", c.getIdContenido(),
                "titulo", c.getTitulo(),
                "tipo", c.getTipo(),
                "anioLanzamiento", c.getAnioLanzamiento(),
                "sinopsis", c.getSinopsis() != null ? c.getSinopsis() : "",
                "duracionMin", c.getDuracionMin(),
                "generosIds", contenidoRepo.findGeneroIdsByContenido(c.getIdContenido()),
                "directoresIds", contenidoRepo.findDirectorIdsByContenido(c.getIdContenido())
        );
    }

    private Contenido extraerContenido(Map<String, Object> body) {
        Contenido c = new Contenido();
        c.setTitulo(body.getOrDefault("titulo", "").toString());
        c.setTipo(body.getOrDefault("tipo", "").toString());
        c.setAnioLanzamiento(body.containsKey("anioLanzamiento")
                ? Integer.parseInt(body.get("anioLanzamiento").toString()) : 0);
        c.setSinopsis(body.containsKey("sinopsis") ? body.get("sinopsis").toString() : null);
        c.setDuracionMin(body.containsKey("duracionMin")
                ? Integer.parseInt(body.get("duracionMin").toString()) : 0);
        return c;
    }

    @SuppressWarnings("unchecked")
    private List<Integer> extraerIds(Map<String, Object> body, String campo) {
        Object val = body.get(campo);
        if (val instanceof List<?> lista) {
            return lista.stream()
                    .map(o -> Integer.parseInt(o.toString()))
                    .toList();
        }
        return List.of();
    }

    private void validar(Contenido c) {
        if (c.getTitulo().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El título es obligatorio");
        if (c.getTipo().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo es obligatorio");
        if (c.getDuracionMin() <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La duración debe ser mayor que 0");
    }
}
