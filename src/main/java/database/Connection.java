package database;

import java.sql.DriverManager;
import java.sql.SQLException;

import io.github.cdimascio.dotenv.Dotenv;

public class Connection {
    private Connection() {
    }

    public static java.sql.Connection connect() throws SQLException {
        return DriverManager.getConnection(Configuration.URL, Configuration.USER, Configuration.PASSWORD);
    }

    private static class Configuration {
        private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();
        private static final String URL = value(DOTENV, "DB_URL", "");
        private static final String USER = value(DOTENV, "DB_USERNAME", "");
        private static final String PASSWORD = value(DOTENV, "DB_PASSWORD", "");
    }

    private static String value(Dotenv dotenv, String key, String defaultValue) {
        String value = dotenv.get(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
