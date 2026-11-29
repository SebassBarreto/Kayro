package com.backend.repository;

import com.backend.model.Usuario;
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
public class UsuarioRepository {

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate namedJdbc;

    private final RowMapper<Usuario> rowMapper = (rs, rowNum) -> {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setNombre(rs.getString("nombre"));
        u.setCorreoElectronico(rs.getString("correo_electronico"));
        u.setContrasena(rs.getString("contrasena"));
        u.setFechaRegistro(rs.getDate("fecha_registro").toLocalDate());
        return u;
    };

    public UsuarioRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
    }

    public List<Usuario> findAll() {
        return jdbc.query("SELECT * FROM usuarios ORDER BY id_usuario", rowMapper);
    }

    public Optional<Usuario> findById(int id) {
        try {
            return Optional.ofNullable(
                    jdbc.queryForObject("SELECT * FROM usuarios WHERE id_usuario = ?", rowMapper, id));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Usuario save(Usuario usuario) {
        String sql = """
                INSERT INTO usuarios (nombre, correo_electronico, contrasena, fecha_registro)
                VALUES (:nombre, :correo, :contrasena, CURRENT_DATE)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombre", usuario.getNombre())
                .addValue("correo", usuario.getCorreoElectronico())
                .addValue("contrasena", usuario.getContrasena());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        namedJdbc.update(sql, params, keyHolder, new String[]{"id_usuario"});
        usuario.setIdUsuario(keyHolder.getKey().intValue());
        return usuario;
    }

    public boolean update(Usuario usuario) {
        String sql = """
                UPDATE usuarios
                SET nombre = :nombre, correo_electronico = :correo, contrasena = :contrasena
                WHERE id_usuario = :id
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("nombre", usuario.getNombre())
                .addValue("correo", usuario.getCorreoElectronico())
                .addValue("contrasena", usuario.getContrasena())
                .addValue("id", usuario.getIdUsuario());
        return namedJdbc.update(sql, params) > 0;
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM usuarios WHERE id_usuario = ?", id) > 0;
    }

    // ---- preferencias de género (usuario_genero) ----

    public List<Integer> findGeneroIdsByUsuario(int idUsuario) {
        return jdbc.queryForList(
                "SELECT id_genero FROM usuario_genero WHERE id_usuario = ?",
                Integer.class, idUsuario);
    }

    public void deleteGenerosByUsuario(int idUsuario) {
        jdbc.update("DELETE FROM usuario_genero WHERE id_usuario = ?", idUsuario);
    }

    public void insertGenero(int idUsuario, int idGenero) {
        jdbc.update("INSERT INTO usuario_genero (id_usuario, id_genero) VALUES (?, ?)",
                idUsuario, idGenero);
    }
}
