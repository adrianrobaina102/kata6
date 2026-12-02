# Kata 6 (Iteration 2) — Películas: SQLite y MySQL (`loadByGenre`)

## Objetivo de esta repetición
Repetir la arquitectura de **Puertos y Adaptadores** sobre el dominio `Movie(id, title, year, genre)`, añadiendo una consulta parametrizada por género (`loadByGenre`) y migrando datos de SQLite (`db/sqlite/movies.db`) a MySQL.

## Clases principales
- `architecture/model/Movie.java`: entidad de dominio (`record`).
- `architecture/ports/MovieStore.java`: puerto de salida (`loadAll`, `load`, `loadByGenre`, `store`).
- `infrastructure/adapters/SqlMovieStore.java`: adaptador JDBC con interfaz interna `SqlDialect`.
- `infrastructure/dialects/SqliteDialect.java` y `MySqlDialect.java`: dialectos SQL.
- `infrastructure/Main.java`: guarda en SQLite, migra a MySQL y verifica `loadAll`, `load(1)` y `loadByGenre("SCI_FI")`.

## Cómo compilar, probar y ejecutar
```bash
docker compose up -d
mvn test
mvn clean compile
```
Ejecutar `software.ulpgc.katas.infrastructure.Main` con *Working directory* en la raíz del proyecto.

## Vídeo explicativo
- **Enlace:** https://youtu.be/rlOhBdO4re0 (duración máxima 7 minutos).
