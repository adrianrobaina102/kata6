package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.architecture.model.Movie;
import software.ulpgc.katas.architecture.ports.MovieStore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqlMovieStore implements MovieStore {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement addMovieStatement;
    private final PreparedStatement loadMovieStatement;
    private final PreparedStatement loadByGenreStatement;

    public SqlMovieStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.connection.setAutoCommit(false);
        this.statement = connection.createStatement();
        this.statement.execute(dialect.createMoviesTable());
        this.addMovieStatement = connection.prepareStatement(dialect.addMovie());
        this.loadByGenreStatement = connection.prepareStatement(dialect.loadByGenre());
        this.loadMovieStatement = connection.prepareStatement(dialect.loadById());
    }

    @Override
    public List<Movie> loadAll() {
        try (ResultSet resultSet = this.statement.executeQuery(dialect.loadAll())) {
            return load(resultSet);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Movie> load(ResultSet resultSet) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        while (resultSet.next())
        {
            movies.add(readMovie(resultSet));
        }
        return movies;
    }

    private Movie readMovie(ResultSet resultSet) throws SQLException {
        return new Movie(
                resultSet.getInt(1),
                resultSet.getString(2),
                resultSet.getInt(3),
                resultSet.getString(4)
        );
    }

    @Override
    public Movie load(int id) {
        try {
            loadMovieStatement.setInt(1, id);
            try (ResultSet resultSet = loadMovieStatement.executeQuery()) {
                List<Movie> movies = load(resultSet);
                return movies.isEmpty() ? null : movies.getFirst();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Movie> loadByGenre(String genre) {
        try {
            loadByGenreStatement.setString(1, genre);
            try (ResultSet resultSet = loadByGenreStatement.executeQuery()) {
                List<Movie> movies = load(resultSet);
                return movies.isEmpty() ? null : movies;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(Movie movie) {
        try {
            save(movie);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void save(Movie movie) throws SQLException {
        addMovieStatement.setInt(1, movie.id());
        addMovieStatement.setString(2, movie.title());
        addMovieStatement.setInt(3, movie.year());
        addMovieStatement.setString(4, movie.genre());
        addMovieStatement.execute();
    }

    @Override
    public void store(List<Movie> movies) {
       try {
           for (Movie movie : movies)
               save(movie);
           connection.commit();
       } catch (Exception e) {
           throw new RuntimeException(e);
       }
    }

    @Override
    public void close() throws Exception {
        try {
            addMovieStatement.close();
            loadMovieStatement.close();
            loadByGenreStatement.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public interface SqlDialect {
            String createMoviesTable();
            String addMovie();
            String loadAll();
            String loadById();
            String loadByGenre();
    }

}
