package software.ulpgc.katas.infrastructure.adapters;

import software.ulpgc.katas.architecture.model.Person;
import software.ulpgc.katas.architecture.ports.PersonStore;

import java.io.IOException;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class SqlPersonStore implements PersonStore {
    private final Connection connection;
    private final SqlDialect dialect;
    private final Statement statement;
    private final PreparedStatement addPersonStatement;
    private final PreparedStatement loadPersonStatement;
    public SqlPersonStore(Connection connection, SqlDialect dialect) throws SQLException {
        this.connection = connection;
        this.dialect = dialect;
        this.statement = connection.createStatement();
        this.connection.setAutoCommit(false);
        this.statement.execute(dialect.createPeopleTable());
        this.loadPersonStatement = this.connection.prepareStatement(dialect.loadById());
        this.addPersonStatement = this.connection.prepareStatement(dialect.addPerson());
    }

    @Override
    public List<Person> loadAll() {
        try(ResultSet resultSet = this.statement.executeQuery(dialect.loadAll())) {
            return load(resultSet);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Person> load(ResultSet resultSet) throws SQLException {
        List<Person> people = new ArrayList<>();
        while (resultSet.next())
        {
            people.add(readPerson(resultSet));
        }
        return people;
    }

    private Person readPerson(ResultSet resultSet) throws SQLException {
        return new Person(
                resultSet.getInt(1),
                resultSet.getString(2),
                Instant.ofEpochSecond(resultSet.getLong(3))
        );
    }

    @Override
    public Person load(int id) {
        try {
            loadPersonStatement.setInt(1, id);
            try(ResultSet resultSet = loadPersonStatement.executeQuery()) {
                List<Person> people = load(resultSet);
                return people.isEmpty() ? null : people.getFirst();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(Person person) {
        try {
            save(person);
            this.connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void save(Person person) throws SQLException {
        addPersonStatement.setInt(1, person.id());
        addPersonStatement.setString(2, person.name());
        addPersonStatement.setLong(3, person.birthday().getEpochSecond());
        addPersonStatement.execute();
    }

    @Override
    public void store(List<Person> people) {
        try {
            for (Person person : people)
                save(person);
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            addPersonStatement.close();
            loadPersonStatement.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public interface SqlDialect
    {
        String createPeopleTable();
        String addPerson();
        String loadAll();
        String loadById();
    }
}
