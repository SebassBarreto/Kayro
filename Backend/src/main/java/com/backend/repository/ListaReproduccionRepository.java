package com.backend.repository;

import com.backend.model.ListaReproduccion;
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
public class ListaReproduccionRepository {

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate namedJdbc;

    private final RowMapper<ListaReproduccion> rowMapper = (rs, rowNum) -> {
        ListaReproduccion l = new ListaReproduccion();
        l.setIdLista(rs.getInt("id_lista"));
        l.setIdUsuario(rs.getInt("id_usuario"));
        l.setNombre(rs.getString("nombre"));
        l.setDescripcion(rs.getString("descripcion"));
        l.setFechaCreacion(rs.getDate("fecha_creacion").toLocalDate());
        return l;
    };

    public ListaReproduccionRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
    }

    public List<ListaReproduccion> findAll() {
        return jdbc.query("SELECT * FROM listas_reproduccion ORDER BY id_lista", rowMapper);
    }

    public Optional<ListaReproduccion> findById(int id) {
        try {
            return Optional.ofNullable(jdbc.queryForObject(
                    "SELECT * FROM listas_reproduccion WHERE id_lista = ?", rowMapper, id));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public ListaReproduccion save(ListaReproduccion l) {
        String sql = """
                INSERT INTO listas_reproduccion (id_usuario, nombre, descripcion, fecha_creacion)
                VALUES (:idUsuario, :nombre, :descripcion, CURRENT_DATE)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idUsuario", l.getIdUsuario())
                .addValue("nombre", l.getNombre())
                .addValue("descripcion", l.getDescripcion());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedJdbc.update(sql, params, keyHolder, new String[]{"id_lista"});
        l.setIdLista(keyHolder.getKey().intValue());
        return l;
    }

    public boolean update(ListaReproduccion l) {
        String sql = """
                UPDATE listas_reproduccion SET nombre = :nombre, descripcion = :descripcion
                WHERE id_lista = :id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombre", l.getNombre())
                .addValue("descripcion", l.getDescripcion())
                .addValue("id", l.getIdLista());
        return namedJdbc.update(sql, params) > 0;
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM listas_reproduccion WHERE id_lista = ?", id) > 0;
    }

    // ---- contenidos de la lista ----

    public List<Integer> findContenidoIds(int idLista) {
        return jdbc.queryForList(
                "SELECT id_contenido FROM lista_contenido WHERE id_lista = ?",
                Integer.class, idLista);
    }

    public boolean existsContenidoEnLista(int idLista, int idContenido) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM lista_contenido WHERE id_lista = ? AND id_contenido = ?",
                Integer.class, idLista, idContenido);
        return count != null && count > 0;
    }

    public void agregarContenido(int idLista, int idContenido) {
        jdbc.update("INSERT INTO lista_contenido (id_lista, id_contenido) VALUES (?, ?)",
                idLista, idContenido);
    }

    public boolean quitarContenido(int idLista, int idContenido) {
        return jdbc.update(
                "DELETE FROM lista_contenido WHERE id_lista = ? AND id_contenido = ?",
                idLista, idContenido) > 0;
    }
}
