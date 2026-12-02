package software.ulpgc.katas.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.katas.architecture.model.Book;
import software.ulpgc.katas.architecture.ports.BookStore;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqlBookStoreTest {

    @Test
    void should_store_and_load_books_in_sqlite() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
             BookStore store = new SqlBookStore(connection, new SqliteDialect())) {

            store.store(List.of(
                    new Book(1, "Dune", "Frank Herbert", 1965),
                    new Book(2, "Children of Dune", "Frank Herbert", 1976),
                    new Book(3, "Foundation", "Isaac Asimov", 1951)
            ));

            assertEquals(3, store.loadAll().size());
            assertEquals("Dune", store.load(1).title());
            assertNull(store.load(999));
            assertEquals(2, store.loadByAuthor("Frank Herbert").size());
        }
    }
}
