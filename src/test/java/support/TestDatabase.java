package support;

import java.sql.Connection;
import java.sql.SQLException;

import database.SetupHandler;

public final class TestDatabase {
    private static boolean schemaReady;

    private TestDatabase() {
    }

    public static Connection connect() throws SQLException {
        Connection connection = database.Connection.connect();
        ensureSchema(connection);
        return connection;
    }

    public static synchronized void ensureSchema(Connection connection) throws SQLException {
        if (!schemaReady) {
            SetupHandler.setup(connection);
            schemaReady = true;
        }
    }
}
