-- =====================================================================
-- KAYRO · Vistas (PostgreSQL)
-- Ejecutar después de 01_schema.sql y 02_data.sql.
-- =====================================================================

-- ---------------------------------------------------------------------
-- VISTA: v_ranking_contenidos
-- Combina las tablas contenidos y resenas (JOIN + GROUP BY).
-- Muestra, por obra, la calificación promedio y el número de reseñas,
-- dejando solo las obras con al menos 5 reseñas (pregunta P1) para que
-- el promedio sea representativo. Resuelve RF-11.
-- Usada en el endpoint GET /reportes/ranking (que aplica LIMIT 10).
-- ---------------------------------------------------------------------
CREATE OR REPLACE VIEW v_ranking_contenidos AS
SELECT
    c.id_contenido,
    c.titulo,
    c.tipo,
    ROUND(AVG(r.calificacion), 2) AS promedio_calificacion,
    COUNT(r.id_resena)            AS total_resenas
FROM contenidos c
         JOIN resenas r ON r.id_contenido = c.id_contenido
GROUP BY c.id_contenido, c.titulo, c.tipo
HAVING COUNT(r.id_resena) >= 5
ORDER BY promedio_calificacion DESC, total_resenas DESC;

-- ---------------------------------------------------------------------
-- VISTA: v_tendencias_mensuales
-- Combina favoritos, resenas y contenidos.
-- Por cada mes y obra cuenta cuántas veces se marcó como favorita
-- (favoritos.fecha_marcado) y cuántas reseñas recibió (resenas.fecha).
-- Se usa UNION ALL de los eventos antes de agrupar para que los
-- favoritos y las reseñas no se multipliquen entre sí en el JOIN.
-- Resuelve RF-12 (panel de obras más favoritas y más reseñadas por período).
-- Usada en el endpoint GET /reportes/tendencias?desde=&hasta=
-- (filtra por la columna mes).
-- ---------------------------------------------------------------------
CREATE OR REPLACE VIEW v_tendencias_mensuales AS
SELECT
    e.mes,
    c.id_contenido,
    c.titulo,
    SUM(e.favoritos)::INT AS total_favoritos,
    SUM(e.resenas)::INT   AS total_resenas
FROM (
         SELECT DATE_TRUNC('month', f.fecha_marcado)::DATE AS mes,
             f.id_contenido,
                1 AS favoritos,
                0 AS resenas
         FROM favoritos f
         UNION ALL
         SELECT DATE_TRUNC('month', r.fecha)::DATE AS mes,
             r.id_contenido,
                0 AS favoritos,
                1 AS resenas
         FROM resenas r
     ) e
         JOIN contenidos c ON c.id_contenido = e.id_contenido
GROUP BY e.mes, c.id_contenido, c.titulo;