package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.katas.architecture.model.Book;
import software.ulpgc.katas.architecture.ports.BookStore;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonBookStoreTest {

    @Test
    void should_store_and_load_books_in_json(@TempDir Path tempDir) throws Exception {
        Path jsonFile = tempDir.resolve("books.json");
        try (BookStore store = new JsonBookStore(jsonFile.toFile(), new Gson())) {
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
