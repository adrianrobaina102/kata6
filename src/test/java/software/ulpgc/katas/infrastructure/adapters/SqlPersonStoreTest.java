package software.ulpgc.katas.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;
import software.ulpgc.katas.infrastructure.dialects.SqliteDialect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqlPersonStoreTest {

    @Test
    void should_store_and_load_people_in_sqlite() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
             PersonStore store = new SqlPersonStore(connection, new SqliteDialect())) {

            List<Person> people = List.of(
                    new Person(1, "Ana", Instant.parse("2000-01-15T00:00:00Z")),
                    new Person(2, "Luis", Instant.parse("1999-07-22T00:00:00Z"))
            );
            store.store(people);

            assertEquals(2, store.loadAll().size());
            assertEquals("Ana", store.load(1).name());
            assertNull(store.load(999));
        }
    }
}
