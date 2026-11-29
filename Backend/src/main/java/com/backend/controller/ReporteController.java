package com.backend.controller;

import com.backend.model.AuditoriaResena;
import com.backend.repository.ReporteRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteRepository repo;

    public ReporteController(ReporteRepository repo) {
        this.repo = repo;
    }

    // R4 / F6 — top de obras por calificación promedio (vista v_ranking_contenidos)
    @GetMapping("/ranking")
    public ResponseEntity<List<Map<String, Object>>> ranking(
            @RequestParam(defaultValue = "10") int limite) {
        return ResponseEntity.ok(repo.findRanking(limite));
    }

    // R4 / F6 — tendencias mensuales de favoritos y reseñas por período (vista v_tendencias_mensuales)
    @GetMapping("/tendencias")
    public ResponseEntity<List<Map<String, Object>>> tendencias(
            @RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta) {
        return ResponseEntity.ok(repo.findTendencias(desde, hasta));
    }

    // Historial de auditoría de reseñas eliminadas
    @GetMapping("/auditoria")
    public ResponseEntity<List<AuditoriaResena>> auditoria() {
        return ResponseEntity.ok(repo.findAuditoria());
    }
}
