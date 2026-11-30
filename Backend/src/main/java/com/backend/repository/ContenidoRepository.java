package com.backend.repository;

import com.backend.model.Contenido;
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
public class ContenidoRepository {

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate namedJdbc;

    private final RowMapper<Contenido> rowMapper = (rs, rowNum) -> {
        Contenido c = new Contenido();
        c.setIdContenido(rs.getInt("id_contenido"));
        c.setTitulo(rs.getString("titulo"));
        c.setTipo(rs.getString("tipo"));
        c.setAnioLanzamiento(rs.getInt("anio_lanzamiento"));
        c.setSinopsis(rs.getString("sinopsis"));
        c.setDuracionMin(rs.getInt("duracion_min"));
        return c;
    };

    public ContenidoRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
    }

    public List<Contenido> findAll() {
        return jdbc.query("SELECT * FROM contenidos ORDER BY id_contenido", rowMapper);
    }

    public Optional<Contenido> findById(int id) {
        try {
            return Optional.ofNullable(jdbc.queryForObject(
                    "SELECT * FROM contenidos WHERE id_contenido = ?", rowMapper, id));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Contenido save(Contenido c) {
        String sql = """
                INSERT INTO contenidos (titulo, tipo, anio_lanzamiento, sinopsis, duracion_min)
                VALUES (:titulo, :tipo, :anio, :sinopsis, :duracion)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("titulo", c.getTitulo())
                .addValue("tipo", c.getTipo())
                .addValue("anio", c.getAnioLanzamiento())
                .addValue("sinopsis", c.getSinopsis())
                .addValue("duracion", c.getDuracionMin());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedJdbc.update(sql, params, keyHolder, new String[]{"id_contenido"});
        c.setIdContenido(keyHolder.getKey().intValue());
        return c;
    }

    public boolean update(Contenido c) {
        String sql = """
                UPDATE contenidos
                SET titulo = :titulo, tipo = :tipo, anio_lanzamiento = :anio,
                    sinopsis = :sinopsis, duracion_min = :duracion
                WHERE id_contenido = :id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("titulo", c.getTitulo())
                .addValue("tipo", c.getTipo())
                .addValue("anio", c.getAnioLanzamiento())
                .addValue("sinopsis", c.getSinopsis())
                .addValue("duracion", c.getDuracionMin())
                .addValue("id", c.getIdContenido());
        return namedJdbc.update(sql, params) > 0;
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM contenidos WHERE id_contenido = ?", id) > 0;
    }

    // ---- relaciones N:M ----

    public void insertGenero(int idContenido, int idGenero) {
        jdbc.update("INSERT INTO contenido_genero (id_contenido, id_genero) VALUES (?, ?)",
                idContenido, idGenero);
    }

    public void deleteGeneros(int idContenido) {
        jdbc.update("DELETE FROM contenido_genero WHERE id_contenido = ?", idContenido);
    }

    public void insertDirector(int idContenido, int idDirector) {
        jdbc.update("INSERT INTO contenido_director (id_contenido, id_director) VALUES (?, ?)",
                idContenido, idDirector);
    }

    public void deleteDirectores(int idContenido) {
        jdbc.update("DELETE FROM contenido_director WHERE id_contenido = ?", idContenido);
    }

    public List<Integer> findGeneroIdsByContenido(int idContenido) {
        return jdbc.queryForList(
                "SELECT id_genero FROM contenido_genero WHERE id_contenido = ?",
                Integer.class, idContenido);
    }

    public List<Integer> findDirectorIdsByContenido(int idContenido) {
        return jdbc.queryForList(
                "SELECT id_director FROM contenido_director WHERE id_contenido = ?",
                Integer.class, idContenido);
    }

    // ---- búsqueda dinámica (F5) ----

    public List<Contenido> buscar(String titulo, String tipo, Integer idGenero,
                                   Integer idDirector, Integer anio) {
        StringBuilder sql = new StringBuilder("""
                SELECT DISTINCT c.* FROM contenidos c
                LEFT JOIN contenido_genero cg ON cg.id_contenido = c.id_contenido
                LEFT JOIN contenido_director cd ON cd.id_contenido = c.id_contenido
                WHERE 1=1
                """);
        MapSqlParameterSource params = new MapSqlParameterSource();

        if (titulo != null && !titulo.isBlank()) {
            sql.append(" AND LOWER(c.titulo) LIKE LOWER(:titulo)");
            params.addValue("titulo", "%" + titulo + "%");
        }
        if (tipo != null && !tipo.isBlank()) {
            sql.append(" AND c.tipo = :tipo");
            params.addValue("tipo", tipo);
        }
        if (idGenero != null) {
            sql.append(" AND cg.id_genero = :idGenero");
            params.addValue("idGenero", idGenero);
        }
        if (idDirector != null) {
            sql.append(" AND cd.id_director = :idDirector");
            params.addValue("idDirector", idDirector);
        }
        if (anio != null) {
            sql.append(" AND c.anio_lanzamiento = :anio");
            params.addValue("anio", anio);
        }
        sql.append(" ORDER BY c.id_contenido");
        return namedJdbc.query(sql.toString(), params, rowMapper);
    }

    // ---- subconsultas (R3) ----

    public List<Contenido> findConDuracionMayorAlPromedio() {
        String sql = """
                SELECT * FROM contenidos
                WHERE duracion_min > (SELECT AVG(duracion_min) FROM contenidos)
                ORDER BY duracion_min DESC
                """;
        return jdbc.query(sql, rowMapper);
    }

    public List<Contenido> findSinResenas() {
        String sql = """
                SELECT * FROM contenidos
                WHERE id_contenido NOT IN (SELECT id_contenido FROM resenas)
                ORDER BY titulo
                """;
        return jdbc.query(sql, rowMapper);
    }
}
