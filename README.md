# Kata 6 (Iteration 3) — Libros: SQLite y adaptador JSON (`JsonBookStore`)

## Objetivo de esta repetición
Repetir la arquitectura de **Puertos y Adaptadores** sobre el dominio `Book(id, title, author, year)`, añadiendo una consulta parametrizada por autor (`loadByAuthor`) y un **segundo adaptador sencillo basado en fichero JSON** (`JsonBookStore` con Gson) intercambiable con `SqlBookStore` sin modificar el dominio.

## Clases principales
- `architecture/model/Book.java`: entidad de dominio (`record`).
- `architecture/ports/BookStore.java`: puerto de salida (`loadAll`, `load`, `loadByAuthor`, `store`).
- `infrastructure/adapters/SqlBookStore.java`: adaptador JDBC (`SqliteDialect`, `MySqlDialect`).
- `infrastructure/adapters/JsonBookStore.java`: adaptador de fichero JSON (`db/books.json`).
- `infrastructure/Main.java`: compara `SqlBookStore` (SQLite) y `JsonBookStore` (JSON).

## Cómo compilar, probar y ejecutar
```bash
mvn test
mvn clean compile
```
Ejecutar `software.ulpgc.katas.infrastructure.Main` con *Working directory* en la raíz del proyecto.

## Vídeo explicativo
- **Enlace:** https://youtu.be/rlOhBdO4re0 (duración máxima 7 minutos).
