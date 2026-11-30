# KAYRO

Sistema de gestión, análisis y recomendaciones de contenido audiovisual. Centraliza el catálogo de películas, series y documentales, las reseñas (1 a 5 estrellas), los favoritos y las listas de reproducción de los espectadores, y ofrece a los administradores reportes de tendencias de uso. API REST con Spring Boot + JdbcTemplate sobre PostgreSQL.

## Integrantes

- Miguel Mateo Guillén Guzmán
- Valentina Aguilar Perdomo
- Luis Sebastián Correa Barreto

Bases de Datos · Grupo 020-85 · Universidad Distrital Francisco José de Caldas · Docente: René Alejandro Lobo Quintero

## Requisitos previos

- Java 27 
- Spring 4.0.9
- Maven 4.0.0
- PostgreSQL 19.0 
- Git

## Instalación

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/SebassBarreto/Kayro.git
   cd <Kayro>
   ```
2. Abrir la SQL shell y ejecutar los scripts de `/sql` en orden (o ejecutar `.\setup_db.ps1` en PowerShell para hacerlo automáticamente):
   ```bash
   psql -U postgres -c "CREATE DATABASE kayro;"
   psql -U postgres -d kayro -f sql/01_schema.sql
   psql -U postgres -d kayro -f sql/02_data.sql
   psql -U postgres -d kayro -f sql/03_views.sql
   ```
3. Configurar la conexión. `application.properties` lee variables de entorno (ver `application.properties`):
   ```powershell
   $env:DB_URL="jdbc:postgresql://localhost:5432/kayro"
   $env:DB_USER="postgres"
   $env:DB_PASSWORD="tu_contraseña"
   ```
4. Ejecutar la aplicación:
   ```bash
   mvn spring-boot:run
   ```
   La API queda en `http://localhost:8080` y la interfaz web en `http://localhost:8081` (puedes levantarla con `python -m http.server 8081` dentro de `/Frontend`), estas se comunican mediante CORS.

## Diagrama ER

![Diagrama ER de KAYRO](docs/ERD_kayro.png)

12 tablas: `usuarios`, `contenidos`, `generos`, `directores`, `resenas`, `favoritos`, `listas_reproduccion`, `contenido_genero`, `contenido_director`, `lista_contenido`, `usuario_genero` y `auditoria_resenas`.

## Endpoints

### Usuarios
| Método | URL | Descripción |
| --- | --- | --- |
| GET | /usuarios | Retorna todos los usuarios |
| GET | /usuarios/{id} | Retorna un usuario por id |
| POST | /usuarios | Crea un usuario (con sus géneros preferidos opcionales) |
| PUT | /usuarios/{id} | Actualiza un usuario existente |
| DELETE | /usuarios/{id} | Elimina un usuario |
| PUT | /usuarios/{id}/generos | Reemplaza los géneros preferidos del usuario |

### Contenidos
| Método | URL | Descripción |
| --- | --- | --- |
| GET | /contenidos | Retorna todas las obras del catálogo |
| GET | /contenidos/{id} | Retorna una obra por id, con directores y géneros |
| POST | /contenidos | Registra una obra con sus directores y géneros (transacción) |
| PUT | /contenidos/{id} | Actualiza una obra existente |
| DELETE | /contenidos/{id} | Elimina una obra; 409 si tiene reseñas |
| GET | /contenidos/buscar?titulo=&genero=&director=&anio= | Busca y filtra el catálogo |
| GET | /contenidos/duracion-mayor-promedio | Obras con duración superior al promedio (subconsulta en WHERE) |
| GET | /contenidos/sin-resenas | Obras sin ninguna reseña (subconsulta NOT IN) |
| GET | /contenidos/{id}/resenas | Retorna las reseñas de una obra |

### Géneros
| Método | URL | Descripción |
| --- | --- | --- |
| GET | /generos | Retorna todos los géneros |
| GET | /generos/{id} | Retorna un género por id |
| POST | /generos | Crea un género |
| PUT | /generos/{id} | Actualiza un género existente |
| DELETE | /generos/{id} | Elimina un género; 409 si clasifica obras |

### Directores
| Método | URL | Descripción |
| --- | --- | --- |
| GET | /directores | Retorna todos los directores |
| GET | /directores/{id} | Retorna un director por id |
| POST | /directores | Crea un director |
| PUT | /directores/{id} | Actualiza un director existente |
| DELETE | /directores/{id} | Elimina un director; 409 si tiene obras |

### Reseñas
| Método | URL | Descripción |
| --- | --- | --- |
| GET | /resenas | Retorna todas las reseñas |
| GET | /resenas/{id} | Retorna una reseña por id |
| POST | /resenas | Publica una reseña (1 a 5); 409 si el usuario ya reseñó la obra |
| PUT | /resenas/{id} | Edita calificación o comentario de una reseña |
| DELETE | /resenas/{id} | Elimina la reseña y registra la auditoría (transacción) |

### Favoritos
| Método | URL | Descripción |
| --- | --- | --- |
| GET | /usuarios/{id}/favoritos | Retorna los favoritos de un usuario |
| POST | /usuarios/{id}/favoritos/{idContenido} | Marca una obra como favorita |
| DELETE | /usuarios/{id}/favoritos/{idContenido} | Desmarca una obra como favorita |

### Listas de reproducción
| Método | URL | Descripción |
| --- | --- | --- |
| GET | /listas | Retorna todas las listas |
| GET | /listas/{id} | Retorna una lista por id, con sus obras |
| POST | /listas | Crea una lista |
| PUT | /listas/{id} | Actualiza nombre o descripción de una lista |
| DELETE | /listas/{id} | Elimina una lista |
| POST | /listas/{id}/contenidos/{idContenido} | Agrega una obra a la lista |
| DELETE | /listas/{id}/contenidos/{idContenido} | Quita una obra de la lista |

### Reportes (vistas)
| Método | URL | Descripción |
| --- | --- | --- |
| GET | /reportes/ranking | Top 10 por calificación promedio con al menos 1 reseña (vista `v_ranking_contenidos`) |
| GET | /reportes/tendencias?desde=&hasta= | Obras más favoritas y más reseñadas por mes (vista `v_tendencias_mensuales`) |
| GET | /reportes/auditoria | Consulta el registro de reseñas eliminadas |

## Requerimientos funcionales (R5)

| # | Funcionalidad | Qué hace | Endpoint | Tablas |
| --- | --- | --- | --- | --- |
| F1 | Registro de obra con directores y géneros | Crea la obra y sus asociaciones en una sola transacción; si algo falla, no queda nada a medias | POST /contenidos | Modifica: `contenidos`, `contenido_director`, `contenido_genero` |
| F2 | Publicación de reseña | Valida calificación 1 a 5 y que el usuario no haya reseñado ya la obra (409) | POST /resenas | Modifica: `resenas`. Consulta: `usuarios`, `contenidos` |
| F3 | Eliminación de reseña con auditoría | Borra la reseña y registra ID, usuario y fecha en la misma transacción | DELETE /resenas/{id} | Modifica: `resenas`, `auditoria_resenas` |
| F4 | Favoritos | Marca o desmarca una obra como favorita, guardando la fecha | POST y DELETE /usuarios/{id}/favoritos/{idContenido} | Modifica: `favoritos` |
| F5 | Búsqueda y filtrado del catálogo | Filtra por título, género, director y año de lanzamiento | GET /contenidos/buscar | Consulta: `contenidos`, `contenido_genero`, `generos`, `contenido_director`, `directores` |
| F6 | Panel de tendencias | Ranking por calificación promedio y obras más favoritas y reseñadas por período | GET /reportes/ranking, GET /reportes/tendencias | Consulta (vistas): `contenidos`, `resenas`, `favoritos` |

## Estructura del repositorio

```
/sql      Scripts de esquema, datos de prueba y vistas
/docs     Diagrama ER
/Backend  Código fuente de la API (Spring Boot)
/Frontend Còdigo fuente de la ui, esta fue desarrollada con apoyo de la inteligencia artificial Claude bajo el modelo Sonnet 4.5
/README.md
```
