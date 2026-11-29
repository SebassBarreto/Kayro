# Documentación del Proyecto Final — KAYRO

**Sistema de Gestión, Análisis y Recomendaciones de Contenido Audiovisual**

- **Asignatura:** Bases de Datos (Grupo 020-85)
- **Docente:** René Alejandro Lobo Quintero
- **Integrantes:**
  - Miguel Mateo Guillén Guzmán (`20251020080`)
  - Valentina Aguilar Perdomo (`20242020070`)
  - Luis Sebastián Correa Barreto (`20242020085`)
- **Tecnologías:** PostgreSQL · Java 21 · Spring Boot 4 (`JdbcTemplate`, `Spring Web MVC`, `Bean Validation`, `Springdoc OpenAPI`)

---

## 1.1 Descripción del Sistema

### ¿Qué problema resuelve el sistema?
En las plataformas de streaming actuales, los catálogos son cerrados y las opiniones suelen limitarse a valoraciones simples ("me gusta / no me gusta"), lo que dificulta descubrir obras con criterio real de la audiencia. Además, quienes consumen películas, series y documentales en varios servicios terminan registrando sus pendientes, favoritos y listas en notas dispersas. Por su parte, los administradores y analistas del catálogo carecen de una fuente centralizada para medir tendencias de consumo y preferencias por género o período.

**KAYRO** centraliza en una base de datos relacional en PostgreSQL y una API REST el catálogo audiovisual, las reseñas calificadas, los favoritos, las listas personalizadas y las métricas de uso, garantizando integridad referencial y trazabilidad de auditoría.

### ¿Quiénes son los usuarios?
1. **Espectador:** usuario registrado que declara sus géneros preferidos, explora y filtra el catálogo, publica/edita/elimina sus reseñas (1 a 5 estrellas), marca favoritos y administra sus listas de reproducción.
2. **Administrador / Analista:** gestiona el catálogo maestro (contenidos, géneros y directores), asocia obras con directores y géneros, y consulta métricas y reportes de mercado (obras mejor calificadas, favoritos y reseñas por período).
3. **Administrador de Base de Datos (DBA):** responsable técnico del esquema relacional, permisos, integridad y respaldos de PostgreSQL.

### Funcionalidades principales (incluye requerimientos funcionales R5)
Además de los CRUD completos del catálogo y usuarios (`R2`), el sistema contempla las siguientes funcionalidades propias del dominio (`R5`):

1. **Registro integral de contenido con géneros y directores (`RF-03`, `RF-04`):** crea una obra audiovisual junto con sus asociaciones en `contenido_genero` y `contenido_director` dentro de una única transacción (`@Transactional`), garantizando que no queden obras registradas a medias si ocurre un error.
2. **Publicación y gestión de reseñas con auditoría de eliminación (`RF-06`, `RF-07`, `RNF-06`):** permite calificar (1 a 5) y comentar una obra (máximo una reseña por usuario y contenido, `RN-04`) y, al eliminarla, registra automáticamente `id_resena`, `id_usuario` y `fecha_eliminacion` en `auditoria_resenas` dentro de la misma transacción.
3. **Gestión de listas de reproducción personalizadas (`RF-09`, `RF-10`):** permite crear listas por usuario (sin nombres repetidos por usuario) y agregar o retirar obras en `lista_contenido`.
4. **Gestión de favoritos y preferencias de género (`RF-02`, `RF-08`):** permite al espectador asignar sus géneros favoritos (`usuario_genero`) y marcar o desmarcar obras favoritas (`favoritos`) con fecha de registro (`fecha_marcado`).
5. **Búsqueda dinámica y panel analítico de mercado (`RF-05`, `RF-11`, `RF-12`):** permite filtrar obras por título, tipo, género, director y año, así como consultar la calificación promedio por obra, el ranking de obras con más favoritos/reseñas por período y contenidos sin reseñas.

---

## 1.2 Casos de Uso

| Nombre del caso de uso | Actor | Descripción breve |
| :--- | :--- | :--- |
| **CU-01 · Registrar espectador y géneros preferidos** | Espectador | Registra un usuario validando correo único y formato válido, y asocia uno o más géneros de preferencia en `usuario_genero`. |
| **CU-02 · Registrar contenido audiovisual completo (R5)** | Administrador | Crea una película, serie o documental en `contenidos` y vincula sus géneros y directores en una operación transaccional atómica. |
| **CU-03 · Buscar y filtrar catálogo audiovisual (R5)** | Espectador / Administrador | Consulta obras filtrando dinámicamente por título, tipo, género, director o rango de año junto con su calificación promedio. |
| **CU-04 · Publicar o actualizar reseña** | Espectador | Registra o edita una calificación (1–5) y comentario para una obra existente respetando la unicidad de una reseña por usuario y contenido. |
| **CU-05 · Eliminar reseña con auditoría (R5)** | Espectador | Elimina una reseña existente en `resenas` y guarda el rastro de auditoría (`id_resena`, `id_usuario`, `fecha_eliminacion`) en `auditoria_resenas`. |
| **CU-06 · Marcar o desmarcar contenido favorito (R5)** | Espectador | Agrega o retira una obra en `favoritos` para el usuario autenticado, registrando automáticamente la `fecha_marcado`. |
| **CU-07 · Gestionar listas de reproducción y su contenido (R5)** | Espectador | Crea listas personalizadas por usuario y agrega o remueve contenidos audiovisuales mediante la tabla `lista_contenido`. |
| **CU-08 · Consultar reportes y tendencias de consumo (R5)** | Administrador / Analista | Obtiene métricas agregadas desde vistas y subconsultas SQL: top de obras mejor calificadas, obras sin reseñas y actividad por período. |

---

## 1.3 Diagrama Entidad-Relación

El modelo actual consta de **12 tablas** en PostgreSQL (las 10 entidades iniciales de la Entrega 2 más `usuario_genero` para `RF-02`, `auditoria_resenas` para `RNF-06` y la columna `favoritos.fecha_marcado` para `RF-12` incorporadas en la Entrega 3).

> **Nota para la entrega en Word:** Puedes exportar este diagrama desde Mermaid Live Editor o actualizar el archivo fuente en dbdiagram.io / draw.io para pegar la imagen en el documento Word final.

```mermaid
erDiagram
    usuarios {
        SERIAL id_usuario PK
        VARCHAR_100 nombre
        VARCHAR_100 correo_electronico UK
        VARCHAR_255 contrasena
        DATE fecha_registro
    }

    contenidos {
        SERIAL id_contenido PK
        VARCHAR_150 titulo UK
        VARCHAR_50 tipo
        INT anio_lanzamiento UK
        TEXT sinopsis
        INT duracion_min
    }

    generos {
        SERIAL id_genero PK
        VARCHAR_50 nombre_genero UK
    }

    directores {
        SERIAL id_director PK
        VARCHAR_100 nombre_director
    }

    resenas {
        SERIAL id_resena PK
        INT id_usuario FK
        INT id_contenido FK
        INT calificacion
        TEXT comentario
        DATE fecha
    }

    favoritos {
        INT id_usuario PK,FK
        INT id_contenido PK,FK
        DATE fecha_marcado
    }

    listas_reproduccion {
        SERIAL id_lista PK
        INT id_usuario FK
        VARCHAR_100 nombre
        TEXT descripcion
        DATE fecha_creacion
    }

    contenido_genero {
        INT id_contenido PK,FK
        INT id_genero PK,FK
    }

    contenido_director {
        INT id_contenido PK,FK
        INT id_director PK,FK
    }

    lista_contenido {
        INT id_lista PK,FK
        INT id_contenido PK,FK
    }

    usuario_genero {
        INT id_usuario PK,FK
        INT id_genero PK,FK
    }

    auditoria_resenas {
        SERIAL id_auditoria PK
        INT id_resena
        INT id_usuario FK
        TIMESTAMP fecha_eliminacion
    }

    usuarios ||--o{ resenas : "escribe"
    contenidos ||--o{ resenas : "recibe"
    usuarios ||--o{ favoritos : "marca"
    contenidos ||--o{ favoritos : "es_marcado"
    usuarios ||--o{ listas_reproduccion : "crea"
    listas_reproduccion ||--o{ lista_contenido : "contiene"
    contenidos ||--o{ lista_contenido : "esta_en"
    contenidos ||--o{ contenido_genero : "clasifica"
    generos ||--o{ contenido_genero : "pertenece"
    contenidos ||--o{ contenido_director : "tiene"
    directores ||--o{ contenido_director : "dirige"
    usuarios ||--o{ usuario_genero : "prefiere"
    generos ||--o{ usuario_genero : "es_preferido"
    usuarios |o--o{ auditoria_resenas : "elimina"
```

---

## 1.4 Diccionario de Datos

Definición fiel al script [`Data/dbsetup.sql`](../Data/dbsetup.sql) en PostgreSQL:

### 1. `usuarios`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_usuario` | `SERIAL` | `NOT NULL (PK)` | Identificador único autogenerado del usuario (`RN-01`). |
| `nombre` | `VARCHAR(100)` | `NOT NULL` | Nombre completo mostrado en reseñas y listas; no puede estar vacío. |
| `correo_electronico` | `VARCHAR(100)` | `NOT NULL (UNIQUE)` | Correo electrónico de acceso con formato válido (`%_@_%._%`); no puede repetirse (`RN-02`). |
| `contrasena` | `VARCHAR(255)` | `NOT NULL` | Hash de la contraseña del usuario (longitud apta para BCrypt/Argon2). |
| `fecha_registro` | `DATE` | `NOT NULL (DEFAULT CURRENT_DATE)` | Fecha de registro en la plataforma; no puede ser futura. |

### 2. `contenidos`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_contenido` | `SERIAL` | `NOT NULL (PK)` | Identificador único autogenerado de la obra audiovisual (`RN-01`). |
| `titulo` | `VARCHAR(150)` | `NOT NULL` | Título de la obra; único en combinación con `anio_lanzamiento`. |
| `tipo` | `VARCHAR(50)` | `NOT NULL` | Clasificación del formato: `'Película'`, `'Serie'` o `'Documental'`. |
| `anio_lanzamiento` | `INT` | `NOT NULL` | Año de estreno entre `1888` y el año actual + 2 (`RN-06`). |
| `sinopsis` | `TEXT` | `NULL` | Resumen opcional de la trama de la obra. |
| `duracion_min` | `INT` | `NOT NULL` | Duración en minutos (o por episodio en series); debe ser mayor a `0`. |

### 3. `generos`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_genero` | `SERIAL` | `NOT NULL (PK)` | Identificador único autogenerado del género audiovisual. |
| `nombre_genero` | `VARCHAR(50)` | `NOT NULL (UNIQUE)` | Nombre único del género (p. ej., Ciencia Ficción, Drama, Acción). |

### 4. `directores`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_director` | `SERIAL` | `NOT NULL (PK)` | Identificador único autogenerado del director. |
| `nombre_director` | `VARCHAR(100)` | `NOT NULL` | Nombre completo del director; admite homónimos, pero no valores vacíos. |

### 5. `resenas`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_resena` | `SERIAL` | `NOT NULL (PK)` | Identificador único autogenerado de la reseña (`RN-01`). |
| `id_usuario` | `INT` | `NOT NULL (FK)` | Autor de la reseña; referencia a `usuarios(id_usuario)` (`RN-05`). |
| `id_contenido` | `INT` | `NOT NULL (FK)` | Obra reseñada; referencia a `contenidos(id_contenido)` (`RN-05`). |
| `calificacion` | `INT` | `NOT NULL` | Puntuación entera entre `1` y `5` (`RN-03`). |
| `comentario` | `TEXT` | `NULL` | Opinión textual opcional del espectador sobre la obra. |
| `fecha` | `DATE` | `NOT NULL (DEFAULT CURRENT_DATE)` | Fecha de publicación de la reseña; no puede ser futura. |

### 6. `favoritos`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_usuario` | `INT` | `NOT NULL (PK, FK)` | Usuario que marca el favorito; referencia a `usuarios(id_usuario)` (`RN-10`). |
| `id_contenido` | `INT` | `NOT NULL (PK, FK)` | Obra marcada como favorita; referencia a `contenidos(id_contenido)` (`RN-10`). |
| `fecha_marcado` | `DATE` | `NOT NULL (DEFAULT CURRENT_DATE)` | Fecha en que se marcó como favorito (soporta reportes por período `RF-12`). |

### 7. `listas_reproduccion`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_lista` | `SERIAL` | `NOT NULL (PK)` | Identificador único autogenerado de la lista de reproducción (`RN-01`). |
| `id_usuario` | `INT` | `NOT NULL (FK)` | Propietario de la lista; referencia a `usuarios(id_usuario)`. |
| `nombre` | `VARCHAR(100)` | `NOT NULL` | Nombre de la lista; único por cada usuario. |
| `descripcion` | `TEXT` | `NULL` | Descripción opcional del propósito o temática de la lista. |
| `fecha_creacion` | `DATE` | `NOT NULL (DEFAULT CURRENT_DATE)` | Fecha de creación de la lista; no puede ser posterior a la fecha actual (`RN-09`). |

### 8. `contenido_genero`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_contenido` | `INT` | `NOT NULL (PK, FK)` | Obra clasificada (`RN-08`); referencia a `contenidos(id_contenido)`. |
| `id_genero` | `INT` | `NOT NULL (PK, FK)` | Género asignado a la obra; referencia a `generos(id_genero)`. |

### 9. `contenido_director`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_contenido` | `INT` | `NOT NULL (PK, FK)` | Obra dirigida (`RN-08`); referencia a `contenidos(id_contenido)`. |
| `id_director` | `INT` | `NOT NULL (PK, FK)` | Director asociado a la obra; referencia a `directores(id_director)`. |

### 10. `lista_contenido`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_lista` | `INT` | `NOT NULL (PK, FK)` | Lista de reproducción destino; referencia a `listas_reproduccion(id_lista)`. |
| `id_contenido` | `INT` | `NOT NULL (PK, FK)` | Contenido agregado a la lista; referencia a `contenidos(id_contenido)`. |

### 11. `usuario_genero`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_usuario` | `INT` | `NOT NULL (PK, FK)` | Usuario que declara su preferencia (`RF-02`); referencia a `usuarios(id_usuario)`. |
| `id_genero` | `INT` | `NOT NULL (PK, FK)` | Género preferido por el usuario; referencia a `generos(id_genero)`. |

### 12. `auditoria_resenas`
| Columna | Tipo | Nulo / Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `id_auditoria` | `SERIAL` | `NOT NULL (PK)` | Identificador único del evento de auditoría. |
| `id_resena` | `INT` | `NOT NULL` | ID de la reseña eliminada (`> 0`). Sin FK porque el registro origen ya fue borrado (`RNF-06`). |
| `id_usuario` | `INT` | `NULL (FK)` | Usuario que realizó la eliminación; referencia a `usuarios(id_usuario)` (`SET NULL`). |
| `fecha_eliminacion` | `TIMESTAMP` | `NOT NULL (DEFAULT CURRENT_TIMESTAMP)` | Fecha y hora exacta de la eliminación de la reseña. |

---

## 1.5 Tabla de Restricciones

Resumen completo de restricciones explícitas definidas en [`Data/dbsetup.sql`](../Data/dbsetup.sql):

| Tabla | Columna(s) | Tipo de restricción | Nombre / Expresión y regla de negocio |
| :--- | :--- | :--- | :--- |
| `usuarios` | `id_usuario` | `PRIMARY KEY` | `pk_usuario`: clave primaria única del espectador (`RN-01`). |
| `usuarios` | `correo_electronico` | `UNIQUE` | `uq_usuario_correo`: no puede haber dos usuarios con el mismo correo (`RN-02`). |
| `usuarios` | `nombre` | `CHECK` | `chk_usuario_nombre`: `length(trim(nombre)) > 0` (impide nombres en blanco). |
| `usuarios` | `correo_electronico` | `CHECK` | `chk_usuario_correo_formato`: `correo_electronico LIKE '%_@_%._%'` (valida estructura básica de email). |
| `usuarios` | `fecha_registro` | `DEFAULT` / `CHECK` | `DEFAULT CURRENT_DATE` y `chk_usuario_fecha_registro`: `fecha_registro <= CURRENT_DATE`. |
| `usuarios` | `nombre`, `correo_electronico`, `contrasena`, `fecha_registro` | `NOT NULL` | Campos obligatorios para el registro (`RF-01`). |
| `contenidos` | `id_contenido` | `PRIMARY KEY` | `pk_contenido`: clave primaria única de la obra (`RN-01`). |
| `contenidos` | `(titulo, anio_lanzamiento)` | `UNIQUE` | `uq_contenido_titulo_anio`: evita duplicar la misma obra en el mismo año. |
| `contenidos` | `titulo` | `CHECK` | `chk_contenido_titulo`: `length(trim(titulo)) > 0`. |
| `contenidos` | `tipo` | `CHECK` | `chk_contenido_tipo`: `tipo IN ('Película', 'Serie', 'Documental')`. |
| `contenidos` | `anio_lanzamiento` | `CHECK` | `chk_contenido_anio`: `BETWEEN 1888 AND EXTRACT(YEAR FROM CURRENT_DATE)::INT + 2` (`RN-06`). |
| `contenidos` | `duracion_min` | `CHECK` | `chk_contenido_duracion`: `duracion_min > 0`. |
| `contenidos` | `titulo`, `tipo`, `anio_lanzamiento`, `duracion_min` | `NOT NULL` | Campos obligatorios del catálogo (`sinopsis` es opcional). |
| `generos` | `id_genero` | `PRIMARY KEY` | `pk_genero`: clave primaria única del género. |
| `generos` | `nombre_genero` | `UNIQUE` / `CHECK` / `NOT NULL` | `uq_genero_nombre` y `chk_genero_nombre`: `length(trim(nombre_genero)) > 0`. |
| `directores` | `id_director` | `PRIMARY KEY` | `pk_director`: clave primaria única del director. |
| `directores` | `nombre_director` | `CHECK` / `NOT NULL` | `chk_director_nombre`: `length(trim(nombre_director)) > 0`. |
| `resenas` | `id_resena` | `PRIMARY KEY` | `pk_resena`: clave primaria única de la reseña (`RN-01`). |
| `resenas` | `(id_usuario, id_contenido)` | `UNIQUE` | `uq_resena_usuario_contenido`: un usuario solo publica una reseña por obra (`RN-04`). |
| `resenas` | `calificacion` | `CHECK` / `NOT NULL` | `chk_resena_calificacion`: `calificacion BETWEEN 1 AND 5` (`RN-03`). |
| `resenas` | `fecha` | `DEFAULT` / `CHECK` / `NOT NULL` | `DEFAULT CURRENT_DATE` y `chk_resena_fecha`: `fecha <= CURRENT_DATE`. |
| `resenas` | `id_usuario`, `id_contenido` | `NOT NULL` | Toda reseña pertenece obligatoriamente a usuario y contenido (`RN-05`). |
| `favoritos` | `(id_usuario, id_contenido)` | `PRIMARY KEY` | `pk_favorito`: un usuario no puede marcar dos veces la misma obra como favorita. |
| `favoritos` | `fecha_marcado` | `DEFAULT` / `CHECK` / `NOT NULL` | `DEFAULT CURRENT_DATE` y `chk_favorito_fecha`: `fecha_marcado <= CURRENT_DATE`. |
| `listas_reproduccion` | `id_lista` | `PRIMARY KEY` | `pk_lista`: clave primaria única de la lista (`RN-01`). |
| `listas_reproduccion` | `(id_usuario, nombre)` | `UNIQUE` | `uq_lista_usuario_nombre`: un usuario no puede repetir nombres en sus listas. |
| `listas_reproduccion` | `nombre` | `CHECK` / `NOT NULL` | `chk_lista_nombre`: `length(trim(nombre)) > 0`. |
| `listas_reproduccion` | `fecha_creacion` | `DEFAULT` / `CHECK` / `NOT NULL` | `DEFAULT CURRENT_DATE` y `chk_lista_fecha`: `fecha_creacion <= CURRENT_DATE` (`RN-09`). |
| `listas_reproduccion` | `id_usuario` | `NOT NULL` | Toda lista debe pertenecer a un usuario. |
| `contenido_genero` | `(id_contenido, id_genero)` | `PRIMARY KEY` | `pk_contenido_genero`: evita asignar dos veces el mismo género a una obra. |
| `contenido_director` | `(id_contenido, id_director)` | `PRIMARY KEY` | `pk_contenido_director`: evita duplicar el mismo director en una obra. |
| `lista_contenido` | `(id_lista, id_contenido)` | `PRIMARY KEY` | `pk_lista_contenido`: evita duplicar una misma obra dentro de la misma lista. |
| `usuario_genero` | `(id_usuario, id_genero)` | `PRIMARY KEY` | `pk_usuario_genero`: evita duplicar un género preferido para el mismo usuario. |
| `auditoria_resenas` | `id_auditoria` | `PRIMARY KEY` | `pk_auditoria_resena`: identificador único del registro de auditoría. |
| `auditoria_resenas` | `id_resena` | `CHECK` / `NOT NULL` | `chk_auditoria_id_resena`: `id_resena > 0`. |
| `auditoria_resenas` | `fecha_eliminacion` | `DEFAULT` / `NOT NULL` | `DEFAULT CURRENT_TIMESTAMP`: guarda fecha y hora exacta de la eliminación. |

---

## 1.6 Tabla de Llaves Foráneas — `ON DELETE` y `ON UPDATE`

Todas las **14 llaves foráneas** definidas en [`Data/dbsetup.sql`](../Data/dbsetup.sql):

| Tabla (FK) | Referencia a | ON DELETE | ON UPDATE | ¿Por qué? |
| :--- | :--- | :--- | :--- | :--- |
| `resenas.id_usuario` (`fk_resena_usuario`) | `usuarios(id_usuario)` | `CASCADE` | `CASCADE` | Una reseña no tiene sentido sin su autor; si el usuario se elimina, sus reseñas se retiran con él. |
| `resenas.id_contenido` (`fk_resena_contenido`) | `contenidos(id_contenido)` | `RESTRICT` | `CASCADE` | Regla `RN-07`: no se puede eliminar una obra del catálogo si tiene reseñas registradas. |
| `favoritos.id_usuario` (`fk_favorito_usuario`) | `usuarios(id_usuario)` | `CASCADE` | `CASCADE` | Los favoritos son personales del usuario; si se elimina la cuenta, sus favoritos se eliminan. |
| `favoritos.id_contenido` (`fk_favorito_contenido`) | `contenidos(id_contenido)` | `CASCADE` | `CASCADE` | Si una obra sin reseñas sale del catálogo, su marca de favorito no debe quedar huérfana (`RN-10`). |
| `listas_reproduccion.id_usuario` (`fk_lista_usuario`) | `usuarios(id_usuario)` | `CASCADE` | `CASCADE` | Las listas pertenecen al usuario; si el usuario se borra, sus listas también. |
| `contenido_genero.id_contenido` (`fk_contgen_contenido`) | `contenidos(id_contenido)` | `CASCADE` | `CASCADE` | La asociación de géneros de una obra depende directamente de la existencia de la obra. |
| `contenido_genero.id_genero` (`fk_contgen_genero`) | `generos(id_genero)` | `RESTRICT` | `CASCADE` | `generos` es catálogo maestro: impide borrar un género mientras existan obras clasificadas en él. |
| `contenido_director.id_contenido` (`fk_contdir_contenido`) | `contenidos(id_contenido)` | `CASCADE` | `CASCADE` | La relación de autoría depende de la obra; si la obra se elimina, se retira su vínculo. |
| `contenido_director.id_director` (`fk_contdir_director`) | `directores(id_director)` | `RESTRICT` | `CASCADE` | `directores` es catálogo maestro: impide eliminar un director que tenga obras registradas. |
| `lista_contenido.id_lista` (`fk_listacont_lista`) | `listas_reproduccion(id_lista)` | `CASCADE` | `CASCADE` | Es el detalle de la lista; al borrar la lista se eliminan sus elementos asociados. |
| `lista_contenido.id_contenido` (`fk_listacont_contenido`) | `contenidos(id_contenido)` | `CASCADE` | `CASCADE` | Si la obra sale del catálogo, se retira automáticamente de las listas de reproducción. |
| `usuario_genero.id_usuario` (`fk_usugen_usuario`) | `usuarios(id_usuario)` | `CASCADE` | `CASCADE` | Las preferencias pertenecen al usuario; si el usuario se elimina, se eliminan sus preferencias. |
| `usuario_genero.id_genero` (`fk_usugen_genero`) | `generos(id_genero)` | `RESTRICT` | `CASCADE` | Protege el catálogo maestro de géneros mientras algún usuario lo tenga como preferencia. |
| `auditoria_resenas.id_usuario` (`fk_audit_usuario`) | `usuarios(id_usuario)` | `SET NULL` | `CASCADE` | El registro histórico de auditoría debe conservarse aunque el usuario sea eliminado del sistema (`RNF-06`). |

---

## 1.7 Tabla de Endpoints de la API

> **Nota de estado:** Especificación de la API REST proyectada para implementar en `Backend/` (Spring Boot + `JdbcTemplate`) cumpliendo los requerimientos `R2` (CRUD completo en >= 5 entidades), `R3` (>= 2 subconsultas), `R4` (>= 2 vistas SQL) y `R5` (>= 5 funcionalidades de negocio).

### A. CRUD Completo (`R2` — 5 entidades principales)

#### Usuarios (`/api/usuarios`)
| Método | URL | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/usuarios` | Lista todos los usuarios registrados (`200`). |
| `GET` | `/api/usuarios/{id}` | Retorna un usuario por su `id_usuario` (`200` o `404`). |
| `POST` | `/api/usuarios` | Registra un nuevo usuario (`201`, `400`/`409` si viola `UNIQUE` o `CHECK`). |
| `PUT` | `/api/usuarios/{id}` | Actualiza los datos de un usuario existente (`200` o `404`). |
| `DELETE` | `/api/usuarios/{id}` | Elimina un usuario por su id (`200`/`204` o `404`). |

#### Contenidos (`/api/contenidos`)
| Método | URL | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/contenidos` | Lista el catálogo completo o filtrado por título, tipo, género, director o año (`200`). |
| `GET` | `/api/contenidos/{id}` | Retorna el detalle de una obra por `id_contenido` (`200` o `404`). |
| `POST` | `/api/contenidos` | Crea un nuevo contenido audiovisual (`201`). |
| `PUT` | `/api/contenidos/{id}` | Actualiza un contenido existente (`200` o `404`). |
| `DELETE` | `/api/contenidos/{id}` | Elimina un contenido si no tiene reseñas; si tiene reseñas retorna error `409` por `RN-07` (`200`/`204`, `404`, `409`). |

#### Géneros (`/api/generos`)
| Método | URL | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/generos` | Lista todos los géneros disponibles (`200`). |
| `GET` | `/api/generos/{id}` | Retorna un género por `id_genero` (`200` o `404`). |
| `POST` | `/api/generos` | Crea un nuevo género audiovisual (`201`). |
| `PUT` | `/api/generos/{id}` | Actualiza el nombre de un género (`200` o `404`). |
| `DELETE` | `/api/generos/{id}` | Elimina un género si no está en uso por obras o preferencias (`200`/`204`, `404`, `409`). |

#### Directores (`/api/directores`)
| Método | URL | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/directores` | Lista todos los directores registrados (`200`). |
| `GET` | `/api/directores/{id}` | Retorna un director por `id_director` (`200` o `404`). |
| `POST` | `/api/directores` | Registra un nuevo director (`201`). |
| `PUT` | `/api/directores/{id}` | Actualiza los datos de un director (`200` o `404`). |
| `DELETE` | `/api/directores/{id}` | Elimina un director si no tiene contenidos asociados (`200`/`204`, `404`, `409`). |

#### Reseñas (`/api/resenas`)
| Método | URL | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/resenas` | Lista todas las reseñas registradas (`200`). |
| `GET` | `/api/resenas/{id}` | Retorna una reseña por `id_resena` (`200` o `404`). |
| `POST` | `/api/resenas` | Publica una nueva reseña validando calificación 1–5 y unicidad usuario/contenido (`201`). |
| `PUT` | `/api/resenas/{id}` | Actualiza calificación y comentario de una reseña existente (`200` o `404`). |
| `DELETE` | `/api/resenas/{id}` | Elimina una reseña y registra la auditoría en `auditoria_resenas` (`200`/`204` o `404`). |

#### Listas de Reproducción (`/api/listas`)
| Método | URL | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/listas` | Lista todas las listas de reproducción (`200`). |
| `GET` | `/api/listas/{id}` | Retorna una lista con sus contenidos asociados (`200` o `404`). |
| `POST` | `/api/listas` | Crea una nueva lista de reproducción para un usuario (`201`). |
| `PUT` | `/api/listas/{id}` | Actualiza nombre o descripción de una lista (`200` o `404`). |
| `DELETE` | `/api/listas/{id}` | Elimina una lista de reproducción (`200`/`204` o `404`). |

---

### B. Funcionalidades de Dominio (`R5` — operaciones transaccionales y compuestas)

| Método | URL | Descripción |
| :--- | :--- | :--- |
| `POST` | `/api/contenidos/completo` | Crea un contenido junto con sus `generosIds` y `directoresIds` en una sola transacción (`@Transactional`, rollback completo si falla un FK o validación). |
| `POST` | `/api/usuarios/{id}/generos` | Asigna uno o varios géneros preferidos a un usuario en `usuario_genero` (`200`/`201`). |
| `POST` | `/api/favoritos` | Marca un contenido como favorito para un usuario (`201`). |
| `DELETE` | `/api/favoritos/{idUsuario}/{idContenido}` | Desmarca un contenido favorito de un usuario (`200`/`204` o `404`). |
| `POST` | `/api/listas/{idLista}/contenidos/{idContenido}` | Agrega un contenido a una lista de reproducción (`201`). |
| `DELETE` | `/api/listas/{idLista}/contenidos/{idContenido}` | Remueve un contenido de una lista de reproducción (`200`/`204` o `404`). |

---

### C. Subconsultas (`R3`) y Vistas SQL (`R4`)

| Método | URL | Tipo SQL | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/reportes/duracion-superior-promedio` | Subconsulta (`R3`) | Retorna obras con `duracion_min` superior al `AVG(duracion_min)` del catálogo. |
| `GET` | `/api/reportes/contenidos-sin-resenas` | Subconsulta (`R3`) | Retorna contenidos que aún no tienen reseñas (`NOT IN` / `NOT EXISTS`, pregunta P7). |
| `GET` | `/api/reportes/usuarios-resena-genero?genero=...` | Subconsulta (`R3`) | Lista usuarios que han reseñado obras de un género específico (`IN`). |
| `GET` | `/api/reportes/catalogo-resumen` | Vista (`R4`) | Consulta la vista `vw_catalogo_resumen` (`JOIN` entre contenidos, reseñas, géneros y directores con calificación promedio). |
| `GET` | `/api/reportes/tendencias-periodo?desde=...&hasta=...` | Vista (`R4`) | Consulta la vista `vw_tendencias_contenido` para obtener obras más agregadas a favoritos y más reseñadas por período (`RF-12`). |
