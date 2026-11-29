package com.backend.repository;

import com.backend.model.Director;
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
public class DirectorRepository {

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate namedJdbc;

    private final RowMapper<Director> rowMapper = (rs, rowNum) -> {
        Director d = new Director();
        d.setIdDirector(rs.getInt("id_director"));
        d.setNombreDirector(rs.getString("nombre_director"));
        return d;
    };

    public DirectorRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
    }

    public List<Director> findAll() {
        return jdbc.query("SELECT * FROM directores ORDER BY nombre_director", rowMapper);
    }

    public Optional<Director> findById(int id) {
        try {
            Director d = jdbc.queryForObject(
                    "SELECT * FROM directores WHERE id_director = ?", rowMapper, id);
            return Optional.ofNullable(d);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Director save(Director director) {
        String sql = "INSERT INTO directores (nombre_director) VALUES (:nombreDirector)";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombreDirector", director.getNombreDirector());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedJdbc.update(sql, params, keyHolder, new String[]{"id_director"});
        director.setIdDirector(keyHolder.getKey().intValue());
        return director;
    }

    public boolean update(Director director) {
        String sql = "UPDATE directores SET nombre_director = :nombreDirector WHERE id_director = :id";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombreDirector", director.getNombreDirector())
                .addValue("id", director.getIdDirector());
        return namedJdbc.update(sql, params) > 0;
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM directores WHERE id_director = ?", id) > 0;
    }
}
