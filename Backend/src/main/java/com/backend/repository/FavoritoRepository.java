package com.backend.repository;

import com.backend.model.Favorito;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class FavoritoRepository {

    private final JdbcTemplate jdbc;

    private final RowMapper<Favorito> rowMapper = (rs, rowNum) -> {
        Favorito f = new Favorito();
        f.setIdUsuario(rs.getInt("id_usuario"));
        f.setIdContenido(rs.getInt("id_contenido"));
        f.setFechaMarcado(rs.getDate("fecha_marcado").toLocalDate());
        return f;
    };

    public FavoritoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Favorito> findByUsuario(int idUsuario) {
        return jdbc.query(
                "SELECT * FROM favoritos WHERE id_usuario = ? ORDER BY fecha_marcado DESC",
                rowMapper, idUsuario);
    }

    public Optional<Favorito> findByUsuarioAndContenido(int idUsuario, int idContenido) {
        try {
            return Optional.ofNullable(jdbc.queryForObject(
                    "SELECT * FROM favoritos WHERE id_usuario = ? AND id_contenido = ?",
                    rowMapper, idUsuario, idContenido));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public void save(int idUsuario, int idContenido) {
        jdbc.update(
                "INSERT INTO favoritos (id_usuario, id_contenido) VALUES (?, ?)",
                idUsuario, idContenido);
    }

    public boolean delete(int idUsuario, int idContenido) {
        return jdbc.update(
                "DELETE FROM favoritos WHERE id_usuario = ? AND id_contenido = ?",
                idUsuario, idContenido) > 0;
    }
}
