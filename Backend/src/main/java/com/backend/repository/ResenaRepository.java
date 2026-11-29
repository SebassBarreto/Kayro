package com.backend.repository;

import com.backend.model.Resena;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ResenaRepository {

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate namedJdbc;

    private final RowMapper<Resena> rowMapper = (rs, rowNum) -> {
        Resena r = new Resena();
        r.setIdResena(rs.getInt("id_resena"));
        r.setIdUsuario(rs.getInt("id_usuario"));
        r.setIdContenido(rs.getInt("id_contenido"));
        r.setCalificacion(rs.getInt("calificacion"));
        r.setComentario(rs.getString("comentario"));
        r.setFecha(rs.getDate("fecha").toLocalDate());
        return r;
    };

    public ResenaRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
    }

    public List<Resena> findAll() {
        return jdbc.query("SELECT * FROM resenas ORDER BY fecha DESC", rowMapper);
    }

    public Optional<Resena> findById(int id) {
        try {
            return Optional.ofNullable(jdbc.queryForObject(
                    "SELECT * FROM resenas WHERE id_resena = ?", rowMapper, id));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<Resena> findByContenido(int idContenido) {
        return jdbc.query(
                "SELECT * FROM resenas WHERE id_contenido = ? ORDER BY fecha DESC",
                rowMapper, idContenido);
    }

    public boolean existsByUsuarioAndContenido(int idUsuario, int idContenido) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM resenas WHERE id_usuario = ? AND id_contenido = ?",
                Integer.class, idUsuario, idContenido);
        return count != null && count > 0;
    }

    public Resena save(Resena r) {
        String sql = """
                INSERT INTO resenas (id_usuario, id_contenido, calificacion, comentario, fecha)
                VALUES (:idUsuario, :idContenido, :calificacion, :comentario, CURRENT_DATE)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idUsuario", r.getIdUsuario())
                .addValue("idContenido", r.getIdContenido())
                .addValue("calificacion", r.getCalificacion())
                .addValue("comentario", r.getComentario());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedJdbc.update(sql, params, keyHolder, new String[]{"id_resena"});
        r.setIdResena(keyHolder.getKey().intValue());
        return r;
    }

    public boolean update(Resena r) {
        String sql = """
                UPDATE resenas SET calificacion = :calificacion, comentario = :comentario
                WHERE id_resena = :id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("calificacion", r.getCalificacion())
                .addValue("comentario", r.getComentario())
                .addValue("id", r.getIdResena());
        return namedJdbc.update(sql, params) > 0;
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM resenas WHERE id_resena = ?", id) > 0;
    }

    public void registrarAuditoria(int idResena, Integer idUsuario) {
        jdbc.update(
                "INSERT INTO auditoria_resenas (id_resena, id_usuario) VALUES (?, ?)",
                idResena, idUsuario);
    }
}
