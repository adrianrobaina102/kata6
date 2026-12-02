package software.ulpgc.katas.infrastructure;

import com.google.gson.Gson;
import software.ulpgc.katas.architecture.model.Book;
import software.ulpgc.katas.architecture.ports.BookStore;
import software.ulpgc.katas.infrastructure.adapters.JsonBookStore;
import software.ulpgc.katas.infrastructure.adapters.SqlBookStore;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

public class Main {
    static void main(String[] args) {
        List<Book> sampleBooks = List.of(
                new Book(1, "Dune", "Frank Herbert", 1965),
                new Book(2, "Children of Dune", "Frank Herbert", 1976),
                new Book(3, "Foundation", "Isaac Asimov", 1951)
        );

        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:db/sqlite/books.db");
             BookStore sqlStore = new SqlBookStore(connection, new SqliteDialect());
             BookStore jsonStore = new JsonBookStore(new File("db/books.json"), new Gson())) {

            sqlStore.store(sampleBooks);
            jsonStore.store(sqlStore.loadAll());

            System.out.println("=== SQLite (loadAll) ===");
            sqlStore.loadAll().forEach(System.out::println);

            System.out.println("\n=== JSON (loadAll) ===");
            jsonStore.loadAll().forEach(System.out::println);

            System.out.println("\n=== Búsqueda por autor (Frank Herbert) ===");
            System.out.println("SQLite -> " + sqlStore.loadByAuthor("Frank Herbert"));
            System.out.println("JSON   -> " + jsonStore.loadByAuthor("Frank Herbert"));
        } catch (SQLException e) {
            System.err.println("Error de conexión o consulta SQL: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
        }
    }
}
