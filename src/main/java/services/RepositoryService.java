package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.Repository;

public class RepositoryService extends JdbcService {
    public RepositoryService(Connection connection) { super(connection); }

    public void create(Repository repository) throws SQLException {
        String sql = "INSERT INTO repository (id, owner_id, name) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, repository.getId());
            statement.setLong(2, repository.getOwnerId());
            statement.setString(3, repository.getName());
            statement.executeUpdate();
        }
    }

    public Repository findById(long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM repository WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? fromResultSet(resultSet) : null;
            }
        }
    }

    public List<Repository> findAll() throws SQLException {
        List<Repository> repositories = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM repository ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) repositories.add(fromResultSet(resultSet));
        }
        return repositories;
    }

    public void update(Repository repository) throws SQLException {
        String sql = "UPDATE repository SET owner_id = ?, name = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, repository.getOwnerId());
            statement.setString(2, repository.getName());
            statement.setLong(3, repository.getId());
            statement.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException { deleteById(connection, "repository", id); }

    private static Repository fromResultSet(ResultSet resultSet) throws SQLException {
        return new Repository(resultSet.getLong("id"), resultSet.getLong("owner_id"), resultSet.getString("name"));
    }
}
