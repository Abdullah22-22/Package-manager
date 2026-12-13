package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.Installation;

public class InstallationService extends JdbcService {
    public InstallationService(Connection connection) { super(connection); }

    public void create(Installation installation) throws SQLException {
        String sql = "INSERT INTO installation (id, user_id, version_id, installed_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, installation.getId());
            statement.setLong(2, installation.getUserId());
            statement.setLong(3, installation.getVersionId());
            statement.setTimestamp(4, timestamp(installation.getInstalledAt()));
            statement.executeUpdate();
        }
    }

    public Installation findById(long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM installation WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? fromResultSet(resultSet) : null;
            }
        }
    }

    public List<Installation> findAll() throws SQLException {
        List<Installation> installations = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM installation ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) installations.add(fromResultSet(resultSet));
        }
        return installations;
    }

    public void update(Installation installation) throws SQLException {
        String sql = "UPDATE installation SET user_id = ?, version_id = ?, installed_at = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, installation.getUserId());
            statement.setLong(2, installation.getVersionId());
            statement.setTimestamp(3, timestamp(installation.getInstalledAt()));
            statement.setLong(4, installation.getId());
            statement.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException { deleteById(connection, "installation", id); }

    private static Installation fromResultSet(ResultSet resultSet) throws SQLException {
        return new Installation(resultSet.getLong("id"), resultSet.getLong("user_id"),
                resultSet.getLong("version_id"), date(resultSet, "installed_at"));
    }
}
