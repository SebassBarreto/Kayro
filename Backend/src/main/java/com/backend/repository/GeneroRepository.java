package com.backend.repository;

import com.backend.model.Genero;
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
public class GeneroRepository {

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate namedJdbc;

    private final RowMapper<Genero> rowMapper = (rs, rowNum) -> {
        Genero g = new Genero();
        g.setIdGenero(rs.getInt("id_genero"));
        g.setNombreGenero(rs.getString("nombre_genero"));
        return g;
    };

    public GeneroRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
    }

    public List<Genero> findAll() {
        return jdbc.query("SELECT * FROM generos ORDER BY nombre_genero", rowMapper);
    }

    public Optional<Genero> findById(int id) {
        try {
            Genero g = jdbc.queryForObject(
                    "SELECT * FROM generos WHERE id_genero = ?", rowMapper, id);
            return Optional.ofNullable(g);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Genero save(Genero genero) {
        String sql = "INSERT INTO generos (nombre_genero) VALUES (:nombreGenero)";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombreGenero", genero.getNombreGenero());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedJdbc.update(sql, params, keyHolder, new String[]{"id_genero"});
        genero.setIdGenero(keyHolder.getKey().intValue());
        return genero;
    }

    public boolean update(Genero genero) {
        String sql = "UPDATE generos SET nombre_genero = :nombreGenero WHERE id_genero = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombreGenero", genero.getNombreGenero())
                .addValue("id", genero.getIdGenero());
        return namedJdbc.update(sql, params) > 0;
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM generos WHERE id_genero = ?", id) > 0;
    }
}
