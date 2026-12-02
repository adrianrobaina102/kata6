package software.ulpgc.katas.infrastructure.dialects;

import software.ulpgc.katas.infrastructure.adapters.SqlBookStore;

public class MySqlDialect implements SqlBookStore.SqlDialect {

    private static final String CREATE_BOOKS_TABLE = """
            CREATE TABLE IF NOT EXISTS `books` (
                `id` INT NOT NULL,
                `title` VARCHAR(255),
                `author` VARCHAR(255),
                `year` INT,
                PRIMARY KEY (`id`)
            );
            """;

    private static final String ADD_BOOK = """
            INSERT INTO books (id, title, author, year)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                title = VALUES(title),
                author = VALUES(author),
                year = VALUES(year)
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
