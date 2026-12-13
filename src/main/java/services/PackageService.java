package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import models.Package;

public class PackageService extends JdbcService {
    private static final String LOCALIZED_SELECT = """
        SELECT p.id, p.repository_id,
               COALESCE(t.name, p.name) AS name,
               COALESCE(t.description, p.description) AS description
        FROM `package` p
        LEFT JOIN package_translation t ON t.package_id = p.id AND t.locale = ?
        """;

    public PackageService(Connection connection) { super(connection); }

    public void create(Package packageModel) throws SQLException {
        String sql = "INSERT INTO `package` (id, repository_id, name, description) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, packageModel.getId());
            statement.setLong(2, packageModel.getRepositoryId());
            statement.setString(3, packageModel.getName());
            statement.setString(4, packageModel.getDescription());
            statement.executeUpdate();
        }
    }

    public Package findById(long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM `package` WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? fromResultSet(resultSet) : null;
            }
        }
    }

    public List<Package> findAll() throws SQLException {
        List<Package> packages = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM `package` ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) packages.add(fromResultSet(resultSet));
        }
        return packages;
    }

    public Package findById(long id, Locale locale) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LOCALIZED_SELECT + " WHERE p.id = ?")) {
            statement.setString(1, locale.getLanguage());
            statement.setLong(2, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? fromResultSet(resultSet) : null;
            }
        }
    }

    public List<Package> findAll(Locale locale) throws SQLException {
        List<Package> packages = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(LOCALIZED_SELECT + " ORDER BY p.id")) {
            statement.setString(1, locale.getLanguage());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) packages.add(fromResultSet(resultSet));
            }
        }
        return packages;
    }

    public void saveTranslation(long packageId, Locale locale, String name, String description) throws SQLException {
        String sql = """
            INSERT INTO package_translation (package_id, locale, name, description) VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE name = VALUES(name), description = VALUES(description)
            """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, packageId);
            statement.setString(2, locale.getLanguage());
            statement.setString(3, name);
            statement.setString(4, description);
            statement.executeUpdate();
        }
    }

    public void update(Package packageModel) throws SQLException {
        String sql = "UPDATE `package` SET repository_id = ?, name = ?, description = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, packageModel.getRepositoryId());
            statement.setString(2, packageModel.getName());
            statement.setString(3, packageModel.getDescription());
            statement.setLong(4, packageModel.getId());
            statement.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException { deleteById(connection, "`package`", id); }

    private static Package fromResultSet(ResultSet resultSet) throws SQLException {
        return new Package(resultSet.getLong("id"), resultSet.getLong("repository_id"),
                resultSet.getString("name"), resultSet.getString("description"));
    }
}
