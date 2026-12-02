package software.ulpgc.katas.infrastructure.dialects;

import software.ulpgc.katas.infrastructure.adapters.SqlBookStore;

public class SqliteDialect implements SqlBookStore.SqlDialect {

    private static final String CREATE_BOOKS_TABLE = """
            CREATE TABLE IF NOT EXISTS books (
                id INTEGER PRIMARY KEY,
                title TEXT,
                author TEXT,
                year INTEGER
            );
            """;

    private static final String ADD_BOOK = """
            INSERT INTO books (id, title, author, year)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                title = excluded.title,
                author = excluded.author,
                year = excluded.year
            """;

    private static final String LOAD_ALL_BOOKS = "SELECT * FROM books";
    private static final String LOAD_BOOK_WITH_ID = "SELECT * FROM books WHERE id = ?";
    private static final String LOAD_BOOKS_BY_AUTHOR = "SELECT * FROM books WHERE author LIKE ?";

    @Override
    public String createBookTable() {
        return CREATE_BOOKS_TABLE;
    }

    @Override
    public String addBook() {
        return ADD_BOOK;
    }

    @Override
    public String loadAll() {
        return LOAD_ALL_BOOKS;
    }

    @Override
    public String loadByAuthor() {
        return LOAD_BOOKS_BY_AUTHOR;
    }

    @Override
    public String loadById() {
        return LOAD_BOOK_WITH_ID;
    }
}
