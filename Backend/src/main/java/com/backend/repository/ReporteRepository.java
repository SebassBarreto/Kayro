package com.backend.repository;

import com.backend.model.AuditoriaResena;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ReporteRepository {

    private final JdbcTemplate jdbc;

    public ReporteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // R4 — vista v_ranking_contenidos (F6)
    public List<Map<String, Object>> findRanking(int limite) {
        String sql = "SELECT * FROM v_ranking_contenidos LIMIT ?";
        return jdbc.queryForList(sql, limite);
    }

    // R4 — vista v_tendencias_mensuales filtrada por período (F6)
    public List<Map<String, Object>> findTendencias(String desde, String hasta) {
        StringBuilder sql = new StringBuilder("SELECT * FROM v_tendencias_mensuales WHERE 1=1");
        if (desde != null && !desde.isBlank()) sql.append(" AND mes >= '").append(desde).append("'");
        if (hasta != null && !hasta.isBlank()) sql.append(" AND mes <= '").append(hasta).append("'");
        sql.append(" ORDER BY mes DESC, total_favoritos DESC, total_resenas DESC");
        return jdbc.queryForList(sql.toString());
    }

    // Auditoría — historial de reseñas eliminadas
    public List<AuditoriaResena> findAuditoria() {
        RowMapper<AuditoriaResena> rm = (rs, rowNum) -> {
            AuditoriaResena a = new AuditoriaResena();
            a.setIdAuditoria(rs.getInt("id_auditoria"));
            a.setIdResena(rs.getInt("id_resena"));
            int idU = rs.getInt("id_usuario");
            a.setIdUsuario(rs.wasNull() ? null : idU);
            a.setFechaEliminacion(rs.getTimestamp("fecha_eliminacion").toLocalDateTime());
            return a;
        };
        return jdbc.query(
                "SELECT * FROM auditoria_resenas ORDER BY fecha_eliminacion DESC", rm);
    }
}
