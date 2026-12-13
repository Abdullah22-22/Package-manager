package services;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import models.Users;
import support.TestDatabase;

class AuthServiceTest {

    private static final String PREFIX = "authtest-";

    @AfterEach
    void removeTestUsers() throws SQLException {
        try (Connection connection = TestDatabase.connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM users WHERE username LIKE '" + PREFIX + "%'");
        }
    }

    @Test
    void registerCreatesAUserThatCanLogIn() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            AuthService auth = new AuthService(connection);

            Users created = auth.register(PREFIX + "alice", PREFIX + "alice@example.com", "s3cret", "fi");

            Optional<Users> loggedIn = auth.login(PREFIX + "alice", "s3cret");
            assertTrue(loggedIn.isPresent());
            assertEquals(created.getId(), loggedIn.orElseThrow().getId());
            assertEquals(PREFIX + "alice@example.com", loggedIn.orElseThrow().getEmail());
        }
    }

    @Test
    void loginWithTheWrongPasswordFails() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            AuthService auth = new AuthService(connection);
            auth.register(PREFIX + "bob", PREFIX + "bob@example.com", "right", "en");

            assertTrue(auth.login(PREFIX + "bob", "wrong").isEmpty());
        }
    }

    @Test
    void loginWithAnUnknownUserFails() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertTrue(new AuthService(connection).login(PREFIX + "nobody", "any").isEmpty());
        }
    }

    @Test
    void loginRejectsNullArguments() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            AuthService auth = new AuthService(connection);

            assertTrue(auth.login(null, "any").isEmpty());
            assertTrue(auth.login(PREFIX + "anyone", null).isEmpty());
        }
    }

    @Test
    void theStoredPasswordIsNeverPlainText() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            new AuthService(connection)
                .register(PREFIX + "carol", PREFIX + "carol@example.com", "plaintext", "en");

            try (Statement statement = connection.createStatement();
                 var resultSet = statement.executeQuery(
                     "SELECT password_hash FROM users WHERE username = '" + PREFIX + "carol'")) {
                assertTrue(resultSet.next());
                String stored = resultSet.getString(1);
                assertFalse(stored.contains("plaintext"));
                assertEquals(3, stored.split(":").length);
            }
        }
    }

    @Test
    void duplicateUsernameIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            AuthService auth = new AuthService(connection);
            auth.register(PREFIX + "dave", PREFIX + "dave@example.com", "pw", "en");

            assertThrows(IllegalStateException.class,
                () -> auth.register(PREFIX + "dave", PREFIX + "other@example.com", "pw", "en"));
        }
    }

    @Test
    void duplicateEmailIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            AuthService auth = new AuthService(connection);
            auth.register(PREFIX + "erin", PREFIX + "erin@example.com", "pw", "en");

            assertThrows(IllegalStateException.class,
                () -> auth.register(PREFIX + "erin2", PREFIX + "erin@example.com", "pw", "en"));
        }
    }

    @Test
    void blankFieldsAreRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            AuthService auth = new AuthService(connection);

            assertThrows(IllegalArgumentException.class,
                () -> auth.register("", PREFIX + "a@example.com", "pw", "en"));
            assertThrows(IllegalArgumentException.class,
                () -> auth.register(PREFIX + "frank", "", "pw", "en"));
            assertThrows(IllegalArgumentException.class,
                () -> auth.register(PREFIX + "frank", PREFIX + "f@example.com", "  ", "en"));
        }
    }

    @Test
    void theLocaleIsStoredAtRegistrationAndCanBeUpdated() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            AuthService auth = new AuthService(connection);
            Users user = auth.register(PREFIX + "grace", PREFIX + "grace@example.com", "pw", "ar");

            assertEquals("ar", auth.localeOf(user.getId()));

            auth.updateLocale(user.getId(), "ja");

            assertEquals("ja", auth.localeOf(user.getId()));
        }
    }

    @Test
    void aMissingOrBlankLocaleFallsBackToEnglish() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            AuthService auth = new AuthService(connection);
            Users user = auth.register(PREFIX + "heidi", PREFIX + "heidi@example.com", "pw", null);

            assertEquals("en", auth.localeOf(user.getId()));

            auth.updateLocale(user.getId(), "   ");

            assertEquals("en", auth.localeOf(user.getId()));
        }
    }

    @Test
    void theLocaleOfAnUnknownUserFallsBackToEnglish() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertEquals("en", new AuthService(connection).localeOf(-1L));
        }
    }
}
