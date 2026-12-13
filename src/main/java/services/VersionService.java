package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.Version;

public class VersionService extends JdbcService {
    public VersionService(Connection connection) { super(connection); }

    public void create(Version version) throws SQLException {
        String sql = "INSERT INTO version (id, package_id, version_number, release_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, version.getId());
            statement.setLong(2, version.getPackageId());
            statement.setDouble(3, version.getVersionNumber());
            statement.setDate(4, new java.sql.Date(version.getReleaseDate().getTime()));
            statement.executeUpdate();
        }
    }

    public Version findById(long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM version WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? fromResultSet(resultSet) : null;
            }
        }
    }

    public List<Version> findAll() throws SQLException {
        List<Version> versions = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM version ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) versions.add(fromResultSet(resultSet));
        }
        return versions;
    }

    public void update(Version version) throws SQLException {
        String sql = "UPDATE version SET package_id = ?, version_number = ?, release_date = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, version.getPackageId());
            statement.setDouble(2, version.getVersionNumber());
            statement.setDate(3, new java.sql.Date(version.getReleaseDate().getTime()));
            statement.setLong(4, version.getId());
            statement.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException { deleteById(connection, "version", id); }

    private static Version fromResultSet(ResultSet resultSet) throws SQLException {
        return new Version(resultSet.getLong("id"), resultSet.getLong("package_id"),
                resultSet.getDouble("version_number"), resultSet.getDate("release_date"));
    }
}
