package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.model.Movie;
import software.ulpgc.katas.architecture.ports.MovieStore;
import software.ulpgc.katas.infrastructure.adapters.SqlMovieStore;
import software.ulpgc.katas.infrastructure.dialects.MySqlDialect;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

public class Main {
    static void main(String[] args) {
        try (Connection source = DriverManager.getConnection("jdbc:sqlite:db/sqlite/movies.db");
             Connection target = DriverManager.getConnection("jdbc:mysql://localhost:3306/people", "user", "1234");
             MovieStore sourceStore = new SqlMovieStore(source, new SqliteDialect());
             MovieStore targetStore = new SqlMovieStore(target, new MySqlDialect())) {

            // 1. Guardar en SQLite
            sourceStore.store(List.of(
                    new Movie(1, "Inception", 2010, "SCI_FI"),
                    new Movie(2, "Interstellar", 2014, "SCI_FI"),
                    new Movie(3, "The Godfather", 1972, "DRAMA")
            ));
            System.out.println("=== SQLite (loadAll) ===");
            sourceStore.loadAll().forEach(System.out::println);

            // 2. Migrar de SQLite a MySQL
            targetStore.store(sourceStore.loadAll());
            System.out.println("\n=== MySQL (loadAll tras migrar) ===");
            targetStore.loadAll().forEach(System.out::println);

            // 3. Probar load(id) y loadByGenre en ambos
            System.out.println("\n=== Búsqueda por ID (1) ===");
            System.out.println("SQLite -> " + sourceStore.load(1));
            System.out.println("MySQL  -> " + targetStore.load(1));

            System.out.println("\n=== Búsqueda por género (SCI_FI) ===");
            System.out.println("SQLite -> " + sourceStore.loadByGenre("SCI_FI"));
            System.out.println("MySQL  -> " + targetStore.loadByGenre("SCI_FI"));
        } catch (SQLException e) {
            System.err.println("Error de conexión o consulta SQL: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
        }
    }
}
