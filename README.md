# Kata 6 — Persistencia con SQLite (y migración a MySQL)

## Objetivo de la entrega
Implementar persistencia en Java siguiendo el patrón de **Puertos y Adaptadores (Arquitectura Hexagonal)**, de modo que el núcleo de la aplicación dependa únicamente del puerto `PersonStore` y del modelo `Person`, sin acoplarse a `ResultSet`, `Connection` ni a un motor de base de datos concreto.

## Dependencias y versiones
- **JDK:** OpenJDK 27 (`maven.compiler.source` / `target` configurado en `pom.xml`)
- **Gestión de dependencias:** Apache Maven
- **Driver SQLite:** `org.xerial:sqlite-jdbc:3.54.1.0`
- **Driver MySQL:** `com.mysql:mysql-connector-j:26.10.0`
- **Contenedores (Docker / Docker Compose):**
  - `mysql:8.4`
  - `adminer`

## Estructura de la entrega y clases principales

```text
kata6/
├── db/
│   └── sqlite/
│       └── people.db              # Base de datos SQLite
├── docker-compose.yaml            # Contenedores de MySQL 8.4 y Adminer
├── pom.xml                        # Dependencias (sqlite-jdbc, mysql-connector-j)
└── src/main/java/software/ulpgc/katas/
    ├── architecture/
    │   ├── model/
    │   │   └── Person.java        # Entidad de dominio (record id, name, birthday)
    │   └── ports/
    │       └── PersonStore.java   # Puerto de salida (loadAll, load, store)
    └── infrastructure/
        ├── Main.java              # Punto de entrada: lectura en SQLite y migración a MySQL
        ├── adapters/
        │   └── SqlPersonStore.java # Adaptador JDBC con interfaz interna SqlDialect
        └── dialects/
            ├── SqliteDialect.java # Consultas SQL para SQLite
            └── MySqlDialect.java  # Consultas SQL para MySQL
```

## Cómo compilar y ejecutar

### 1. Arrancar MySQL y Adminer (Docker)
Desde la raíz del proyecto:
```bash
docker compose up -d
```
- **MySQL:** `localhost:3306` (base de datos `people`, usuario `user`, contraseña `1234`)
- **Adminer:** `http://localhost:8080`

### 2. Compilar con Maven
```bash
mvn clean compile
```

### 3. Ejecutar
Ejecutar `software.ulpgc.katas.infrastructure.Main` desde IntelliJ IDEA (asegurando que el *Working directory* sea la raíz del proyecto `kata6`) o con Maven/Java.

## Evidencias de verificación

### Ejecución normal (`Main`)
Al ejecutar `Main`, se insertan `Ana` y `Luis` en SQLite (`db/sqlite/people.db`), se migran a MySQL y se verifica tanto `loadAll()` como `load(1)` en ambos motores:

```text
=== SQLite (loadAll) ===
Person[id=1, name=Ana, birthday=2000-01-15T00:00:00Z]
Person[id=2, name=Luis, birthday=1999-07-22T00:00:00Z]

=== MySQL (loadAll tras migrar) ===
Person[id=1, name=Ana, birthday=2000-01-15T00:00:00Z]
Person[id=2, name=Luis, birthday=1999-07-22T00:00:00Z]

=== Búsqueda por ID (1) ===
SQLite -> Person[id=1, name=Ana, birthday=2000-01-15T00:00:00Z]
MySQL  -> Person[id=1, name=Ana, birthday=2000-01-15T00:00:00Z]
```

## Vídeo explicativo
- **Enlace:** https://youtu.be/rlOhBdO4re0 (duración máxima 7 minutos).
