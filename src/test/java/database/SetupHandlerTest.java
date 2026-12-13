package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class SetupHandlerTest {
    private static final List<String> TABLES =
            List.of("users", "repository", "package", "version", "installation", "dependency", "package_translation");

    private static Connection freshDatabase() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:h2:mem:setup-" + UUID.randomUUID() + ";MODE=MariaDB;DATABASE_TO_LOWER=TRUE", "sa", "");
    }

    private static boolean tableExists(Connection connection, String table) throws SQLException {
        try (ResultSet tables = connection.getMetaData()
            .getTables(null, connection.getSchema(), table, new String[] {"TABLE"})) {
            return tables.next();
        }
    }

    private static int countRows(Connection connection, String table) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }

    @Test
    void createsEveryTable() throws SQLException {
        try (Connection connection = freshDatabase()) {
            for (String table : TABLES) {
                assertFalse(tableExists(connection, table), table + " existed before setup");
            }

            SetupHandler.setup(connection);

            for (String table : TABLES) {
                assertTrue(tableExists(connection, table), table + " was not created");
            }
        }
    }

    @Test
    void runningSetupTwiceKeepsExistingData() throws SQLException {
        try (Connection connection = freshDatabase()) {
            SetupHandler.setup(connection);
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "INSERT INTO users (id, username, email, created_at) VALUES (1, 'a', 'a@example.com', NOW())");
            }

            SetupHandler.setup(connection);

            try (Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM users")) {
                resultSet.next();
                assertEquals(1, resultSet.getInt(1));
            }
        }
    }

    @Test
    void schemaEnforcesForeignKeys() throws SQLException {
        try (Connection connection = freshDatabase()) {
            SetupHandler.setup(connection);

            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO repository (id, owner_id, name) VALUES (1, 999, 'orphan')")) {
                assertThrows(SQLException.class, statement::executeUpdate);
            }
        }
    }

    @Test
    void schemaEnforcesUniqueUsernamesAndEmails() throws SQLException {
        try (Connection connection = freshDatabase(); Statement statement = connection.createStatement()) {
            SetupHandler.setup(connection);
            statement.executeUpdate(
                    "INSERT INTO users (id, username, email, created_at) VALUES (1, 'a', 'a@example.com', NOW())");

            assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO users (id, username, email, created_at) VALUES (2, 'a', 'b@example.com', NOW())"));
            assertThrows(SQLException.class, () -> statement.executeUpdate(
                    "INSERT INTO users (id, username, email, created_at) VALUES (3, 'b', 'a@example.com', NOW())"));
        }
    }

    @Test
    void schemaAutoIncrementsIdsWhenNotGiven() throws SQLException {
        try (Connection connection = freshDatabase(); Statement statement = connection.createStatement()) {
            SetupHandler.setup(connection);
            statement.executeUpdate(
                    "INSERT INTO users (username, email, created_at) VALUES ('a', 'a@example.com', NOW())");
            statement.executeUpdate(
                    "INSERT INTO users (username, email, created_at) VALUES ('b', 'b@example.com', NOW())");

            try (ResultSet resultSet = statement.executeQuery("SELECT MAX(id) - MIN(id) FROM users")) {
                resultSet.next();
                assertEquals(1, resultSet.getInt(1));
            }
        }
    }

    @Test
    void failsOnAClosedConnection() throws SQLException {
        Connection connection = freshDatabase();
        connection.close();

        assertThrows(SQLException.class, () -> SetupHandler.setup(connection));
    }

    @Test
    void seedCreatesADefaultUserAndRepository() throws SQLException {
        try (Connection connection = freshDatabase()) {
            SetupHandler.setup(connection);

            SetupHandler.seed(connection);

            assertEquals(1, countRows(connection, "users"));
            assertEquals(1, countRows(connection, "repository"));
        }
    }

    @Test
    void seedDoesNothingWhenAUserAlreadyExists() throws SQLException {
        try (Connection connection = freshDatabase(); Statement statement = connection.createStatement()) {
            SetupHandler.setup(connection);
            statement.executeUpdate(
                "INSERT INTO users (id, username, email, created_at) VALUES (1, 'a', 'a@example.com', NOW())");

            SetupHandler.seed(connection);

            assertEquals(1, countRows(connection, "users"));
            assertEquals(0, countRows(connection, "repository"));
        }
    }
}
