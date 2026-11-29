package com.backend.exception;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Manejador global de excepciones que traduce errores de PostgreSQL y de validación
 * a respuestas JSON claras con el código HTTP correspondiente.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Map<String, String> MENSAJES_RESTRICCION = Map.ofEntries(
            Map.entry("uq_usuario_correo", "Ya existe un usuario registrado con ese correo electrónico"),
            Map.entry("uq_contenido_titulo_anio", "Ya existe una obra con ese título y año de lanzamiento"),
            Map.entry("uq_genero_nombre", "Ya existe un género con ese nombre"),
            Map.entry("uq_resena_usuario_contenido", "El usuario ya publicó una reseña para esta obra"),
            Map.entry("uq_lista_usuario_nombre", "El usuario ya tiene una lista de reproducción con ese nombre"),
            Map.entry("chk_usuario_nombre", "El nombre del usuario no puede estar vacío"),
            Map.entry("chk_usuario_correo_formato", "El formato del correo electrónico no es válido"),
            Map.entry("chk_usuario_fecha_registro", "La fecha de registro no puede ser futura"),
            Map.entry("chk_contenido_titulo", "El título de la obra no puede estar vacío"),
            Map.entry("chk_contenido_tipo", "El tipo debe ser 'Película', 'Serie' o 'Documental'"),
            Map.entry("chk_contenido_anio", "El año de lanzamiento debe estar entre 1888 y el año actual + 2"),
            Map.entry("chk_contenido_duracion", "La duración en minutos debe ser mayor que 0"),
            Map.entry("chk_genero_nombre", "El nombre del género no puede estar vacío"),
            Map.entry("chk_director_nombre", "El nombre del director no puede estar vacío"),
            Map.entry("chk_resena_calificacion", "La calificación debe ser un número entero entre 1 y 5"),
            Map.entry("chk_resena_fecha", "La fecha de la reseña no puede ser futura"),
            Map.entry("chk_favorito_fecha", "La fecha de marcado no puede ser futura"),
            Map.entry("chk_lista_nombre", "El nombre de la lista no puede estar vacío"),
            Map.entry("chk_lista_fecha", "La fecha de creación no puede ser posterior a hoy"),
            Map.entry("fk_resena_contenido", "No se puede eliminar la obra porque tiene reseñas registradas (RN-07)"),
            Map.entry("fk_contgen_genero", "No se puede eliminar el género porque está asociado a obras del catálogo"),
            Map.entry("fk_usugen_genero", "No se puede eliminar el género porque está asociado a preferencias de usuarios"),
            Map.entry("fk_contdir_director", "No se puede eliminar el director porque tiene obras registradas")
    );

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> manejarIntegridad(DataIntegrityViolationException ex) {
        SQLException sqlEx = encontrarSqlException(ex);
        if (sqlEx != null) {
            String sqlState = sqlEx.getSQLState();
            String detalle = sqlEx.getMessage() != null ? sqlEx.getMessage() : "";
            String mensajeMapeado = buscarMensajePorRestriccion(detalle);

            if ("23505".equals(sqlState)) {
                return construirRespuesta(
                        HttpStatus.CONFLICT,
                        mensajeMapeado != null ? mensajeMapeado : "El registro ya existe (violación de unicidad)"
                );
            }
            if ("23503".equals(sqlState)) {
                boolean esRestriccionBorrado = detalle.contains("is still referenced")
                        || detalle.contains("sigue siendo referenciada");
                if (esRestriccionBorrado) {
                    return construirRespuesta(
                            HttpStatus.CONFLICT,
                            mensajeMapeado != null
                                    ? mensajeMapeado
                                    : "No se puede eliminar el registro porque tiene elementos asociados"
                    );
                }
                return construirRespuesta(
                        HttpStatus.BAD_REQUEST,
                        "La referencia indicada no existe en la base de datos"
                );
            }
            if ("23514".equals(sqlState)) {
                return construirRespuesta(
                        HttpStatus.BAD_REQUEST,
                        mensajeMapeado != null
                                ? mensajeMapeado
                                : "Los datos no cumplen las reglas de validación (CHECK)"
                );
            }
            if ("23502".equals(sqlState)) {
                return construirRespuesta(
                        HttpStatus.BAD_REQUEST,
                        "Falta un campo obligatorio para completar la operación"
                );
            }
        }
        return construirRespuesta(HttpStatus.BAD_REQUEST, "Error de integridad en los datos enviados");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .orElse("Datos de entrada inválidos");
        return construirRespuesta(HttpStatus.BAD_REQUEST, mensaje);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, "El cuerpo JSON de la petición es inválido o está mal formado");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> manejarArgumentoInvalido(IllegalArgumentException ex) {
        return construirRespuesta(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(EmptyResultDataAccessException.class)
    public ResponseEntity<Map<String, Object>> manejarNoEncontrado(EmptyResultDataAccessException ex) {
        return construirRespuesta(HttpStatus.NOT_FOUND, "El recurso solicitado no existe");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> manejarResponseStatus(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        HttpStatus estadoFinal = status != null ? status : HttpStatus.BAD_REQUEST;
        String mensaje = ex.getReason() != null ? ex.getReason() : estadoFinal.getReasonPhrase();
        return construirRespuesta(estadoFinal, mensaje);
    }

    private SQLException encontrarSqlException(Throwable ex) {
        Throwable actual = ex;
        while (actual != null) {
            if (actual instanceof SQLException sqlEx) {
                return sqlEx;
            }
            actual = actual.getCause();
        }
        return null;
    }

    private String buscarMensajePorRestriccion(String detalleSql) {
        for (Map.Entry<String, String> entry : MENSAJES_RESTRICCION.entrySet()) {
            if (detalleSql.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    private ResponseEntity<Map<String, Object>> construirRespuesta(HttpStatus status, String mensaje) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("mensaje", mensaje);
        return ResponseEntity.status(status).body(body);
    }
}
