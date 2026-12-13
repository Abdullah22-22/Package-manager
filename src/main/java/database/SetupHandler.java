
package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class SetupHandler {

    private static final String UTF8MB4 =
        " DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

    private SetupHandler() {
    }

    public static void setup(Connection connection) throws SQLException {
        String charset = charsetClause(connection);

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        username VARCHAR(255) NOT NULL UNIQUE,
                        email VARCHAR(255) NOT NULL UNIQUE,
                        password_hash VARCHAR(255) NOT NULL DEFAULT '',
                        locale VARCHAR(10) NOT NULL DEFAULT 'en',
                        created_at TIMESTAMP NOT NULL
                    )
                    """ + charset);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS repository (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        owner_id BIGINT NOT NULL,
                        name VARCHAR(255) NOT NULL UNIQUE,
                        FOREIGN KEY (owner_id) REFERENCES users(id)
                    )
                    """ + charset);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS `package` (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        repository_id BIGINT NOT NULL,
                        name VARCHAR(255) NOT NULL UNIQUE,
                        description TEXT NOT NULL,
                        FOREIGN KEY (repository_id) REFERENCES repository(id)
                    )
                    """ + charset);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS version (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        package_id BIGINT NOT NULL,
                        version_number DOUBLE NOT NULL,
                        release_date DATE NOT NULL,
                        FOREIGN KEY (package_id) REFERENCES `package`(id)
                    )
                    """ + charset);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS installation (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        user_id BIGINT NOT NULL,
                        version_id BIGINT NOT NULL,
                        installed_at TIMESTAMP NOT NULL,
                        FOREIGN KEY (user_id) REFERENCES users(id),
                        FOREIGN KEY (version_id) REFERENCES version(id)
                    )
                    """ + charset);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS dependency (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        version_id BIGINT NOT NULL,
                        depends_on_version_id BIGINT NOT NULL,
                        created_at TIMESTAMP NOT NULL,
                        FOREIGN KEY (version_id) REFERENCES version(id),
                        FOREIGN KEY (depends_on_version_id) REFERENCES version(id)
                    )
                    """ + charset);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS package_translation (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        package_id BIGINT NOT NULL,
                        locale VARCHAR(10) NOT NULL,
                        name VARCHAR(255) NOT NULL,
                        description TEXT NOT NULL,
                        CONSTRAINT uq_package_locale UNIQUE (package_id, locale),
                        FOREIGN KEY (package_id) REFERENCES `package`(id) ON DELETE CASCADE
                    )
                    """ + charset);
        }
    }

    public static void seed(Connection connection) throws SQLException {
        if (!isUsersEmpty(connection)) {
            return;
        }

        String insertUser =
            "INSERT INTO users (id, username, email, password_hash, locale, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement =
                 connection.prepareStatement(insertUser)) {

            statement.setLong(1, 1L);
            statement.setString(2, "pakettimies");
            statement.setString(3, "admin@pakettimies.fi");
            statement.setString(4, "");
            statement.setString(5, "en");
            statement.setTimestamp(
                6, new Timestamp(System.currentTimeMillis())
            );

            statement.executeUpdate();
        }

        try (PreparedStatement statement = connection.prepareStatement(
            "INSERT INTO repository (id, owner_id, name) VALUES (?, ?, ?)")) {

            statement.setLong(1, 1L);
            statement.setLong(2, 1L);
            statement.setString(3, "default");

            statement.executeUpdate();
        }
    }

    private static String charsetClause(Connection connection)
        throws SQLException {

        String product =
            connection.getMetaData().getDatabaseProductName();

        boolean isH2 =
            product != null && product.toLowerCase().contains("h2");

        return isH2 ? "" : UTF8MB4;
    }

    private static boolean isUsersEmpty(Connection connection)
        throws SQLException {

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                 "SELECT COUNT(*) FROM users")) {

            return resultSet.next() && resultSet.getLong(1) == 0;
        }
    }
}
