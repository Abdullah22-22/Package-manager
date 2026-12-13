package controllers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import auth.SessionContext;
import database.ConnectionProvider;
import database.SetupHandler;
import i18n.MessageContext;
import models.Users;

class AuthControllerTest {

    private static final ConnectionProvider UNAVAILABLE = () -> {
        throw new SQLException("Database unavailable");
    };

    @Test
    void prepareDatabaseCreatesSchemaAndSeedsDefaultUser() throws SQLException {
        String url = databaseUrl();
        try (Connection connection = DriverManager.getConnection(url)) {
            AuthController controller = controllerFor(url);

            assertTrue(controller.prepareDatabase());

            QueryResult<Users> users = controller.listUsers();
            assertTrue(users.success());
            assertFalse(users.items().isEmpty());
            assertEquals("", users.message());
        }
    }

    @Test
    void prepareDatabaseReportsFailureWhenConnectionIsUnavailable() {
        assertFalse(guestController().prepareDatabase());
    }

    @Test
    void listUsersReturnsLocalizedErrorWhenConnectionIsUnavailable() {
        QueryResult<Users> users = guestController().listUsers();

        assertFalse(users.success());
        assertTrue(users.items().isEmpty());
        assertFalse(users.message().isBlank());
    }

    @Test
    void loginRejectsUnknownUsernameAndWrongPassword() throws SQLException {
        String url = databaseUrl();
        try (Connection connection = DriverManager.getConnection(url)) {
            SetupHandler.setup(connection);
            SessionContext session = new SessionContext();
            AuthController controller = new AuthController(
                session, () -> DriverManager.getConnection(url), new MessageContext());
            assertTrue(controller.register("tester", "tester@example.com", "password").success());
            controller.logout();

            assertFalse(controller.login("missing", "password").success());
            assertFalse(controller.login("tester", "wrong").success());
            assertTrue(session.isGuest());
            assertEquals("", controller.currentUsername());
        }
    }

    @Test
    void loginReportsConnectionFailures() {
        AuthResult result = guestController().login("tester", "password");

        assertFalse(result.success());
        assertFalse(result.message().isBlank());
    }

    @Test
    void registerRejectsBlankFields() throws SQLException {
        String url = databaseUrl();
        try (Connection connection = DriverManager.getConnection(url)) {
            SetupHandler.setup(connection);
            AuthController controller = controllerFor(url);

            assertFalse(controller.register(" ", "blank@example.com", "password").success());
            assertFalse(controller.register("blank", " ", "password").success());
            assertFalse(controller.register("blank", "blank@example.com", " ").success());
            assertTrue(controller.isGuest());
        }
    }

    @Test
    void registerRejectsDuplicateUsernameAndEmail() throws SQLException {
        String url = databaseUrl();
        try (Connection connection = DriverManager.getConnection(url)) {
            SetupHandler.setup(connection);
            AuthController controller = controllerFor(url);
            assertTrue(controller.register("duplicate", "duplicate@example.com", "password").success());

            assertFalse(controller.register("duplicate", "other@example.com", "password").success());
            assertFalse(controller.register("other", "duplicate@example.com", "password").success());
        }
    }

    @Test
    void registerReportsConnectionFailures() {
        AuthResult result = guestController().register("tester", "tester@example.com", "password");

        assertFalse(result.success());
        assertFalse(result.message().isBlank());
    }

    @Test
    void rememberLanguageIsIgnoredForGuests() {
        assertFalse(guestController().rememberLanguage("fi"));
    }

    @Test
    void rememberLanguageReportsConnectionFailureForSignedInUser() {
        SessionContext session = new SessionContext();
        session.login(new Users(1L, "tester", "tester@example.com"));
        AuthController controller = new AuthController(session, UNAVAILABLE, new MessageContext());

        assertFalse(controller.rememberLanguage("fi"));
    }

    @Test
    void rememberedLanguageIsAppliedOnNextLogin() throws SQLException {
        String url = databaseUrl();
        try (Connection connection = DriverManager.getConnection(url)) {
            SetupHandler.setup(connection);
            MessageContext messages = new MessageContext();
            AuthController controller = new AuthController(
                new SessionContext(), () -> DriverManager.getConnection(url), messages);
            assertTrue(controller.register("linguist", "linguist@example.com", "password").success());
            assertTrue(controller.rememberLanguage("fi"));
            assertTrue(controller.logout().success());

            messages.setLocale(Locale.ENGLISH);
            assertTrue(controller.login("linguist", "password").success());

            assertEquals(Locale.forLanguageTag("fi"), messages.getLocale());
            assertEquals("linguist", controller.currentUsername());
            assertFalse(controller.isGuest());
        }
    }

    private static AuthController guestController() {
        return new AuthController(new SessionContext(), UNAVAILABLE, new MessageContext());
    }

    private static AuthController controllerFor(String url) {
        return new AuthController(
            new SessionContext(), () -> DriverManager.getConnection(url), new MessageContext());
    }

    private static String databaseUrl() {
        return "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MariaDB;DATABASE_TO_LOWER=TRUE";
    }
}
