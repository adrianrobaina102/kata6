# Kata 6 — Persistencia con SQLite (Puertos y Adaptadores)

## Objetivo de la entrega
Implementar persistencia en Java siguiendo el patrón de **Puertos y Adaptadores (Arquitectura Hexagonal)**, de modo que el núcleo de la aplicación dependa únicamente de un puerto de salida (`PersonStore` / `MovieStore` / `BookStore`) y del modelo de dominio, sin acoplarse a `ResultSet`, `Connection` ni a un motor de base de datos concreto.

## Dependencias y versiones
- **JDK:** OpenJDK 27 (`maven.compiler.source` / `target` 27)
- **Gestión de dependencias:** Apache Maven
- **Driver SQLite:** `org.xerial:sqlite-jdbc:3.54.1.0`
- **Driver MySQL:** `com.mysql:mysql-connector-j:26.10.0`
- **Serialización JSON (en `iteration-3`):** `com.google.code.gson:gson:2.15.0`
- **Testing:** `org.junit.jupiter:junit-jupiter:5.11.4` (scope `test`)
- **Contenedores (Docker / Docker Compose):** `mysql:8.4` y `adminer`

## Estructura de la entrega (rama `develop`)

```text
kata6/
├── db/
│   └── sqlite/
│       └── people.db                  # Base de datos SQLite
├── docker-compose.yaml                # Contenedores de MySQL 8.4 y Adminer
├── pom.xml                            # Dependencias Maven
└── src/
    ├── main/java/software/ulpgc/katas/
    │   ├── architecture/
    │   │   ├── model/Person.java      # Entidad de dominio (record)
    │   │   └── ports/PersonStore.java # Puerto de salida
    │   └── infrastructure/
    │       ├── Main.java              # Lectura en SQLite y migración a MySQL
    │       ├── adapters/SqlPersonStore.java
    │       └── dialects/{SqliteDialect,MySqlDialect}.java
    └── test/java/software/ulpgc/katas/infrastructure/adapters/
        └── SqlPersonStoreTest.java    # Tests unitarios JUnit 5 (SQLite en memoria)
```

## Cómo compilar, probar y ejecutar

### 1. Arrancar MySQL y Adminer (Docker)
```bash
docker compose up -d
```
- **MySQL:** `localhost:3306` (base de datos `people`, usuario `user`, contraseña `1234`)
- **Adminer:** `http://localhost:8080`

### 2. Compilar y ejecutar tests
```bash
mvn test
mvn clean compile
```

### 3. Ejecutar
Ejecutar `software.ulpgc.katas.infrastructure.Main` desde IntelliJ IDEA (con *Working directory* en la raíz del proyecto `kata6`).

## Repeticiones de la kata
- **`develop` (Repetición 1):** Dominio `Person(id, name, birthday)` con `PersonStore`, `SqlPersonStore`, `SqliteDialect`, `MySqlDialect` y `SqlPersonStoreTest`.
- **`iteration-2` (Repetición 2):** Dominio `Movie(id, title, year, genre)` con `MovieStore`, `SqlMovieStore`, consulta parametrizada `loadByGenre(String)` y `SqlMovieStoreTest`.
- **`iteration-3` (Repetición 3):** Dominio `Book(id, title, author, year)` con `BookStore`, `SqlBookStore`, consulta parametrizada `loadByAuthor(String)`, segundo adaptador sencillo en fichero JSON (`JsonBookStore` con Gson), `SqlBookStoreTest` y `JsonBookStoreTest`.

## Evidencias de verificación
- **Tests unitarios (JUnit 5):**
  - `develop`: `SqlPersonStoreTest` (SQLite `:memory:`, `store`, `loadAll`, `load(id)`, `load(999) -> null`).
  - `iteration-2`: `SqlMovieStoreTest` (SQLite `:memory:`, `store`, `loadAll`, `load(id)`, `loadByGenre`).
  - `iteration-3`: `SqlBookStoreTest` (SQLite `:memory:`) y `JsonBookStoreTest` (fichero temporal con `@TempDir`).
- **Ejecución de `Main`:**
  - En las 3 ramas se verifica la carga desde SQLite y la comparación con el segundo motor/adaptador (MySQL en `develop` e `iteration-2`; `JsonBookStore` en `iteration-3`).
  - Gestión explícita de `SQLException`: al detener MySQL o faltar la base, se captura el error mostrando un mensaje claro sin devolver listas vacías silenciosas.

## Vídeo explicativo
- **Enlace:** https://youtu.be/rlOhBdO4re0 (duración máxima 7 minutos).
