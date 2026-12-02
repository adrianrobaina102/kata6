package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.architecture.model.Book;
import software.ulpgc.katas.architecture.ports.BookStore;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqlBookStore implements BookStore {
    public interface SqlDialect {
        String createBookTable();
        String addBook();
        String loadAll();
        String loadByAuthor();
        String loadById();
    }
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement loadByAuthorStatement;
    private final PreparedStatement loadByIdStatement;
    private final PreparedStatement addBookStatement;


    public SqlBookStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.connection.setAutoCommit(false);
        this.statement = connection.createStatement();
        this.statement.execute(dialect.createBookTable());
        this.loadByAuthorStatement = connection.prepareStatement(dialect.loadByAuthor());
        this.loadByIdStatement = connection.prepareStatement(dialect.loadById());
        this.addBookStatement = connection.prepareStatement(dialect.addBook());
    }

    @Override
    public List<Book> loadAll() {
        try (ResultSet resultSet = this.statement.executeQuery(dialect.loadAll())) {
            return load(resultSet);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Book> load(ResultSet resultSet) throws SQLException {
        List<Book> books = new ArrayList<>();
        while (resultSet.next())
        {
            books.add(readBook(resultSet));
        }
        return books;
    }

    private Book readBook(ResultSet resultSet) throws SQLException {
        return new Book(
                resultSet.getInt(1),
                resultSet.getString(2),
                resultSet.getString(3),
                resultSet.getInt(4)
        );
    }

    @Override
    public Book load(int id) {
        try {
            loadByIdStatement.setInt(1, id);
            try (ResultSet resultSet = loadByIdStatement.executeQuery()) {
                List<Book> books = load(resultSet);
                return books.isEmpty() ? null : books.getFirst();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Book> loadByAuthor(String author) {
        try {
            loadByAuthorStatement.setString(1, author);
            try (ResultSet resultSet = loadByAuthorStatement.executeQuery()) {
                List<Book> books = load(resultSet);
                return books.isEmpty() ? null : books;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(Book book) {
        try {
            save(book);
            connection.commit();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void save(Book book) throws SQLException {
        addBookStatement.setInt(1, book.id());
        addBookStatement.setString(2, book.title());
        addBookStatement.setString(3, book.author());
        addBookStatement.setInt(4, book.year());
        addBookStatement.execute();
    }

    @Override
    public void store(List<Book> books) {
        try {
            for (Book book : books)
                save(book);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public void close() throws Exception {
        try {
            addBookStatement.close();
            loadByAuthorStatement.close();
            loadByIdStatement.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
