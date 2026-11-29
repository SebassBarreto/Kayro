package com.backend.controller;

import com.backend.model.Favorito;
import com.backend.model.Usuario;
import com.backend.repository.FavoritoRepository;
import com.backend.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepo;
    private final FavoritoRepository favoritoRepo;

    public UsuarioController(UsuarioRepository usuarioRepo, FavoritoRepository favoritoRepo) {
        this.usuarioRepo = usuarioRepo;
        this.favoritoRepo = favoritoRepo;
    }

    // ---- CRUD base ----

    @GetMapping
    public List<Usuario> listar() {
        return usuarioRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtener(@PathVariable int id) {
        return usuarioRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @PostMapping
    public ResponseEntity<Usuario> crear(@RequestBody Usuario usuario) {
        validar(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioRepo.save(usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizar(@PathVariable int id, @RequestBody Usuario usuario) {
        usuarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        validar(usuario);
        usuario.setIdUsuario(id);
        usuarioRepo.update(usuario);
        return ResponseEntity.ok(usuario);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        usuarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        usuarioRepo.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Géneros preferidos (usuario_genero) ----

    @GetMapping("/{id}/generos")
    public ResponseEntity<List<Integer>> obtenerGeneros(@PathVariable int id) {
        usuarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return ResponseEntity.ok(usuarioRepo.findGeneroIdsByUsuario(id));
    }

    @PutMapping("/{id}/generos")
    @Transactional
    public ResponseEntity<Map<String, Object>> reemplazarGeneros(
            @PathVariable int id,
            @RequestBody List<Integer> generosIds) {
        usuarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        usuarioRepo.deleteGenerosByUsuario(id);
        for (int idGenero : generosIds) {
            usuarioRepo.insertGenero(id, idGenero);
        }
        return ResponseEntity.ok(Map.of("mensaje", "Preferencias de género actualizadas", "generosIds", generosIds));
    }

    // ---- Favoritos ----

    @GetMapping("/{id}/favoritos")
    public ResponseEntity<List<Favorito>> obtenerFavoritos(@PathVariable int id) {
        usuarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return ResponseEntity.ok(favoritoRepo.findByUsuario(id));
    }

    @PostMapping("/{id}/favoritos/{idContenido}")
    public ResponseEntity<Map<String, String>> agregarFavorito(
            @PathVariable int id,
            @PathVariable int idContenido) {
        usuarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (favoritoRepo.findByUsuarioAndContenido(id, idContenido).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La obra ya está marcada como favorita");
        }
        favoritoRepo.save(id, idContenido);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Obra marcada como favorita"));
    }

    @DeleteMapping("/{id}/favoritos/{idContenido}")
    public ResponseEntity<Void> eliminarFavorito(
            @PathVariable int id,
            @PathVariable int idContenido) {
        usuarioRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        boolean eliminado = favoritoRepo.delete(id, idContenido);
        if (!eliminado) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El favorito no existe");
        }
        return ResponseEntity.noContent().build();
    }

    // ---- validación simple ----

    private void validar(Usuario u) {
        if (u.getNombre() == null || u.getNombre().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        if (u.getCorreoElectronico() == null || u.getCorreoElectronico().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El correo es obligatorio");
        if (u.getContrasena() == null || u.getContrasena().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
    }
}
