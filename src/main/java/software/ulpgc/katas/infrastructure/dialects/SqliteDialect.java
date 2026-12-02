package software.ulpgc.katas.infrastructure.dialects;

import software.ulpgc.katas.infrastructure.adapters.SqlMovieStore;

public class SqliteDialect implements SqlMovieStore.SqlDialect {

    private static final String CREATE_MOVIES_TABLE = """
            CREATE TABLE IF NOT EXISTS movies (
                id INTEGER PRIMARY KEY,
                title TEXT,
                year INTEGER,
                genre TEXT
            );
            """;

    private static final String ADD_MOVIE = """
            INSERT INTO movies (id, title, year, genre)
            VALUES (?, ?, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                title = excluded.title,
                year = excluded.year,
                genre = excluded.genre
            """;

    private static final String LOAD_ALL_MOVIES = "SELECT * FROM movies";

    private static final String LOAD_MOVIE_WITH_ID = "SELECT * FROM movies WHERE id = ?";

    private static final String LOAD_MOVIES_BY_GENRE = "SELECT * FROM movies WHERE genre LIKE ?";

    @Override
    public String createMoviesTable() {
        return CREATE_MOVIES_TABLE;
    }

    @Override
    public String addMovie() {
        return ADD_MOVIE;
    }

    @Override
    public String loadAll() {
        return LOAD_ALL_MOVIES;
    }

    @Override
    public String loadById() {
        return LOAD_MOVIE_WITH_ID;
    }

    @Override
    public String loadByGenre() {
        return LOAD_MOVIES_BY_GENRE;
    }
}
