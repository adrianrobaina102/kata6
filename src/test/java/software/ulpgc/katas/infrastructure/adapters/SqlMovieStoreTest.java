package software.ulpgc.katas.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.katas.architecture.model.Movie;
import software.ulpgc.katas.architecture.ports.MovieStore;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqlMovieStoreTest {

    @Test
    void should_store_and_load_movies_in_sqlite() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
             MovieStore store = new SqlMovieStore(connection, new SqliteDialect())) {

            List<Movie> movies = List.of(
                    new Movie(1, "Inception", 2010, "SCI_FI"),
                    new Movie(2, "Interstellar", 2014, "SCI_FI"),
                    new Movie(3, "The Godfather", 1972, "DRAMA")
            );
            store.store(movies);

            assertEquals(3, store.loadAll().size());
            assertEquals("Inception", store.load(1).title());
            assertNull(store.load(999));
            assertEquals(2, store.loadByGenre("SCI_FI").size());
        }
    }
}
