package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

import auth.PasswordHasher;
import models.Users;

public class AuthService extends JdbcService {

    private static final String DEFAULT_LOCALE = "en";

    public AuthService(Connection connection) {
        super(connection);
    }

    public Users register(String username, String email, String password, String locale) throws SQLException {
        requireText(username, "Username");
        requireText(email, "Email");
        requireText(password, "Password");

        if (usernameExists(username)) {
            throw new IllegalStateException("error.usernameTaken");
        }
        if (emailExists(email)) {
            throw new IllegalStateException("error.emailTaken");
        }

        String sql = "INSERT INTO users (username, email, password_hash, locale, created_at) "
            + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, email);
            statement.setString(3, PasswordHasher.hash(password));
            statement.setString(4, normalizeLocale(locale));
            statement.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                long id = keys.next() ? keys.getLong(1) : 0L;
                return new Users(id, username, email);
            }
        }
    }

    public Optional<Users> login(String username, String password) throws SQLException {
        if (username == null || password == null) {
            return Optional.empty();
        }

        String sql = "SELECT id, username, email, password_hash FROM users WHERE username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                if (!PasswordHasher.matches(password, resultSet.getString("password_hash"))) {
                    return Optional.empty();
                }
                return Optional.of(new Users(
                    resultSet.getLong("id"),
                    resultSet.getString("username"),
                    resultSet.getString("email")));
            }
        }
    }

    public String localeOf(long userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT locale FROM users WHERE id = ?")) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getString("locale") : DEFAULT_LOCALE;
            }
        }
    }

    public void updateLocale(long userId, String locale) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("UPDATE users SET locale = ? WHERE id = ?")) {
            statement.setString(1, normalizeLocale(locale));
            statement.setLong(2, userId);
            statement.executeUpdate();
        }
    }

    private boolean usernameExists(String username) throws SQLException {
        return exists("SELECT 1 FROM users WHERE username = ?", username);
    }

    private boolean emailExists(String email) throws SQLException {
        return exists("SELECT 1 FROM users WHERE email = ?", email);
    }

    private boolean exists(String sql, String value) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private static String normalizeLocale(String locale) {
        return locale == null || locale.isBlank() ? DEFAULT_LOCALE : locale;
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}
