import java.sql.SQLException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class ConnectionTest {
    public static java.sql.Connection connect() throws SQLException {
        return support.TestDatabase.connect();
    }

    @Test
    void testConnection() throws SQLException {
        try (java.sql.Connection connection = connect()) {
            assertNotNull(connection);
            assertFalse(connection.isClosed());
        }
    }

    @Test
    void testDBCreation() throws SQLException {
        try (java.sql.Connection connection = connect()) {
            assertNotNull(connection);
            assertFalse(connection.isClosed());

            String[] expectedTables = {
                "users", "repository", "package", "version", "installation", "dependency"
            };

            boolean databaseHasSchema = Stream.of(expectedTables)
                    .allMatch(table -> tableExists(connection, table));

            if (!databaseHasSchema) {
                database.SetupHandler.setup(connection);
            }

            for (String table : expectedTables) {
                assertTrue(tableExists(connection, table), "Expected table was not created: " + table);
            }
        }
    }

    private static boolean tableExists(java.sql.Connection connection, String tableName) {
        try (java.sql.ResultSet tables = connection.getMetaData().getTables(
                null, null, tableName, new String[] { "TABLE" })) {
            return tables.next();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not inspect database tables", exception);
        }
    }
}
