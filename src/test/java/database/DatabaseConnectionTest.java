package database;

import java.lang.reflect.Method;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvEntry;

class DatabaseConnectionTest {
    @Test
    void connectReturnsAnOpenUsableConnection() throws SQLException {
        try (java.sql.Connection connection = Connection.connect()) {
            assertNotNull(connection);
            assertFalse(connection.isClosed());
            assertTrue(connection.isValid(5));
            assertNotNull(connection.getMetaData().getURL());
        }
    }

    @Test
    void eachCallOpensANewConnection() throws SQLException {
        try (java.sql.Connection first = Connection.connect();
             java.sql.Connection second = Connection.connect()) {
            assertNotSame(first, second);
            assertFalse(first.isClosed());
            assertFalse(second.isClosed());
        }
    }

    @Test
    void closedConnectionStaysClosed() throws SQLException {
        java.sql.Connection connection = Connection.connect();
        connection.close();

        assertTrue(connection.isClosed());
    }

    @Test
    void valueFallsBackToDefaultForMissingBlankOrWhitespace() throws Exception {
        Dotenv dotenv = fakeDotenv(Map.of("BLANK", "", "SPACES", "   ", "SET", "jdbc:x"));

        assertEquals("default", value(dotenv, "MISSING", "default"));
        assertEquals("default", value(dotenv, "BLANK", "default"));
        assertEquals("default", value(dotenv, "SPACES", "default"));
        assertEquals("jdbc:x", value(dotenv, "SET", "default"));
        assertEquals("", value(dotenv, "MISSING", ""));
    }

    private static String value(Dotenv dotenv, String key, String defaultValue) throws Exception {
        Method method = Connection.class.getDeclaredMethod("value", Dotenv.class, String.class, String.class);
        method.setAccessible(true);
        return (String) method.invoke(null, dotenv, key, defaultValue);
    }

    private static Dotenv fakeDotenv(Map<String, String> values) {
        return new Dotenv() {
            @Override
            public Set<DotenvEntry> entries() {
                return values.entrySet().stream()
                        .map(entry -> new DotenvEntry(entry.getKey(), entry.getValue()))
                        .collect(Collectors.toSet());
            }

            @Override
            public Set<DotenvEntry> entries(Filter filter) {
                return entries();
            }

            @Override
            public String get(String key) {
                return values.get(key);
            }

            @Override
            public String get(String key, String defaultValue) {
                return values.getOrDefault(key, defaultValue);
            }
        };
    }
}
