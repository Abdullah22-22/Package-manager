package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.Dependency;

public class DependencyService extends JdbcService {
    public DependencyService(Connection connection) { super(connection); }

    public void create(Dependency dependency) throws SQLException {
        String sql = "INSERT INTO dependency (id, version_id, depends_on_version_id, created_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, dependency.getId());
            statement.setLong(2, dependency.getVersionId());
            statement.setLong(3, dependency.getDependsOnVersionId());
            statement.setTimestamp(4, timestamp(dependency.getCreatedAt()));
            statement.executeUpdate();
        }
    }

    public Dependency findById(long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM dependency WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? fromResultSet(resultSet) : null;
            }
        }
    }

    public List<Dependency> findAll() throws SQLException {
        List<Dependency> dependencies = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM dependency ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) dependencies.add(fromResultSet(resultSet));
        }
        return dependencies;
    }

    public void update(Dependency dependency) throws SQLException {
        String sql = "UPDATE dependency SET version_id = ?, depends_on_version_id = ?, created_at = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, dependency.getVersionId());
            statement.setLong(2, dependency.getDependsOnVersionId());
            statement.setTimestamp(3, timestamp(dependency.getCreatedAt()));
            statement.setLong(4, dependency.getId());
            statement.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException { deleteById(connection, "dependency", id); }

    private static Dependency fromResultSet(ResultSet resultSet) throws SQLException {
        return new Dependency(resultSet.getLong("id"), resultSet.getLong("version_id"),
                resultSet.getLong("depends_on_version_id"), date(resultSet, "created_at"));
    }
}
