-- Datos de prueba (los de la semana 1 + preferencias y auditoría)
INSERT INTO usuarios (nombre, correo_electronico, contrasena, fecha_registro)
VALUES ('Miguel Guillén', 'miguel@kayro.com', 'hash123', '2026-02-10'),
       ('Valentina Aguilar', 'valentina@kayro.com', 'hash123', '2026-02-12'),
       ('Sebastián Correa', 'sebastian@kayro.com', 'hash123', '2026-02-15'),
       ('Camila Rojas', 'camila@kayro.com', 'hash123', '2026-03-01'),
       ('Andrés Gómez', 'andres@kayro.com', 'hash123', '2026-03-05');
INSERT INTO contenidos (titulo, tipo, anio_lanzamiento, sinopsis, duracion_min)
VALUES ('Inception', 'Película', 2010, 'Un ladrón que roba secretos corporativos a través de los sueños.',
        148),
       ('Stranger Things', 'Serie', 2016, 'Un grupo de niños en los años 80 descubre misterios
sobrenaturales.', 50),
       ('Interstellar', 'Película', 2014, 'Exploradores viajan a través de un agujero de gusano en busca
de un nuevo hogar.', 169),
       ('The Last Dance', 'Documental', 2020, 'Serie documental sobre la carrera de Michael Jordan.', 50),
       ('Obra Sin Reseña', 'Película', 2023, 'Contenido de prueba que aún no ha recibido opiniones.',
        110);
INSERT INTO generos (nombre_genero)
VALUES ('Ciencia Ficción'),
       ('Drama'),
       ('Acción'),
       ('Documental'),
       ('Terror');
INSERT INTO directores (nombre_director)
VALUES ('Christopher Nolan'),
       ('Duffer Brothers'),
       ('Jason Hehir'),
       ('Denis Villeneuve'),
       ('Quentin Tarantino');
INSERT INTO contenido_genero (id_contenido, id_genero)
VALUES (1, 1),
       (1, 3),
       (2, 1),
       (2, 2),
       (3, 1),
       (3, 2),
       (4, 4);
INSERT INTO contenido_director (id_contenido, id_director)
VALUES (1, 1),
       (2, 2),
       (3, 1),
       (4, 3);
INSERT INTO resenas (id_usuario, id_contenido, calificacion, comentario, fecha)
VALUES (1, 1, 5, 'Una obra maestra visual y argumental.', '2026-03-10'),
       (1, 3, 5, 'Impresionante banda sonora y concepto.', '2026-03-12'),
       (2, 2, 4, 'Excelente ambientación de los 80.', '2026-03-15'),
       (3, 1, 4, 'Muy buena, aunque compleja de seguir.', '2026-03-18'),
       (3, 4, 5, 'Inspirador documental deportivo.', '2026-03-20');
INSERT INTO favoritos (id_usuario, id_contenido)
VALUES (1, 1),
       (1, 3),
       (2, 2),
       (3, 4);
INSERT INTO listas_reproduccion (id_usuario, nombre, descripcion, fecha_creacion)
VALUES (1, 'Favoritas Sci-Fi', 'Mis películas de ciencia ficción preferidas', '2026-03-01'),
       (2, 'Maratón de Series', 'Series recomendadas para fines de semana', '2026-03-05'),
       (3, 'Cine Inspirador', 'Documentales y dramas motivadores', '2026-03-10'),
       (1, 'Pendientes', 'Contenidos por ver próximamente', '2026-03-15');
INSERT INTO lista_contenido (id_lista, id_contenido)
VALUES (1, 1),
       (1, 3),
       (2, 2),
       (3, 4);
INSERT INTO usuario_genero (id_usuario, id_genero)
VALUES (1, 1),
       (1, 3),
       (2, 2),
       (3, 1),
       (3, 4),
       (4, 2);
INSERT INTO auditoria_resenas (id_resena, id_usuario, fecha_eliminacion)
VALUES (101, 1, '2026-04-02 10:15:00'),
       (102, 2, '2026-04-05 18:40:00'),
       (103, 3, '2026-04-09 09:05:00'),
       (104, 4, '2026-04-12 21:30:00'),
       (105, 5, '2026-04-15 13:00:00');
