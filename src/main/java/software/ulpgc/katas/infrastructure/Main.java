package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;
import software.ulpgc.katas.infrastructure.adapters.SqlPersonStore;
import software.ulpgc.katas.infrastructure.dialects.MySqlDialect;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

public class Main {
    static void main(String[] args) {
        try(Connection source = DriverManager.getConnection("jdbc:sqlite:db/sqlite/people.db");
        Connection target = DriverManager.getConnection("jdbc:mysql://localhost:3306/people", "user", "1234");) {
            PersonStore sourceStore = new SqlPersonStore(source, new SqliteDialect());
            PersonStore targetStore = new SqlPersonStore(target, new MySqlDialect());
            // 1. Guardar en SQLite
            sourceStore.store(List.of(
                    new Person(1, "Ana", Instant.parse("2000-01-15T00:00:00Z")),
                    new Person(2, "Luis", Instant.parse("1999-07-22T00:00:00Z"))
            ));
            System.out.println("=== SQLite (loadAll) ===");
            sourceStore.loadAll().forEach(System.out::println);

            // 2. Migrar de SQLite a MySQL
            targetStore.store(sourceStore.loadAll());
            System.out.println("\n=== MySQL (loadAll tras migrar) ===");
            targetStore.loadAll().forEach(System.out::println);

            // 3. Probar load(id) en ambos
            System.out.println("\n=== Búsqueda por ID (1) ===");
            System.out.println("SQLite -> " + sourceStore.load(1));
            System.out.println("MySQL  -> " + targetStore.load(1));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
