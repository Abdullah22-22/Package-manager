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
import models.Package;
import models.Repository;

class ControllerDependenciesTest {

    @Test
    void emptyTablesAreSuccessfulQueries() throws SQLException {
        String url = databaseUrl();
        try (Connection connection = DriverManager.getConnection(url)) {
            SetupHandler.setup(connection);
            PackageController controller = new PackageController(
                new SessionContext(), () -> DriverManager.getConnection(url), new MessageContext());

            QueryResult<Package> packages = controller.listPackages();
            QueryResult<Repository> repositories = controller.listRepositories();

            assertTrue(packages.success());
            assertTrue(packages.items().isEmpty());
            assertEquals("", packages.message());
            assertTrue(repositories.success());
            assertTrue(repositories.items().isEmpty());
            assertEquals("", repositories.message());
        }
    }

    @Test
    void connectionFailuresReturnLocalizedErrors() {
        ConnectionProvider unavailable = () -> {
            throw new SQLException("Database unavailable");
        };
        MessageContext messages = new MessageContext();
        messages.setLocale(Locale.forLanguageTag("fi"));
        PackageController controller = new PackageController(new SessionContext(), unavailable, messages);

        QueryResult<Package> packages = controller.listPackages();
        QueryResult<Repository> repositories = controller.listRepositories();

        assertFalse(packages.success());
        assertTrue(packages.items().isEmpty());
        assertEquals("Pakettien lataaminen epäonnistui.", packages.message());
        assertFalse(repositories.success());
        assertTrue(repositories.items().isEmpty());
        assertEquals("Pakettivarastojen lataaminen epäonnistui.", repositories.message());
    }

    @Test
    void queryFailuresAreReportedAndConnectionsAreClosed() throws SQLException {
        try (Connection connection = DriverManager.getConnection(databaseUrl())) {
            PackageController controller = new PackageController(
                new SessionContext(), () -> connection, new MessageContext());

            assertFalse(controller.listPackages().success());
            assertTrue(connection.isClosed());
        }
        try (Connection connection = DriverManager.getConnection(databaseUrl())) {
            PackageController controller = new PackageController(
                new SessionContext(), () -> connection, new MessageContext());

            assertFalse(controller.listRepositories().success());
            assertTrue(connection.isClosed());
        }
    }

    @Test
    void controllersShareInjectedDependenciesWithoutChangingAnotherSession() throws SQLException {
        String url = databaseUrl();
        try (Connection connection = DriverManager.getConnection(url)) {
            SetupHandler.setup(connection);
            ConnectionProvider connections = () -> DriverManager.getConnection(url);
            SessionContext session = new SessionContext();
            MessageContext messages = new MessageContext();
            AuthController auth = new AuthController(session, connections, messages);
            PackageController packages = new PackageController(session, connections, messages);
            AuthController otherAuth = new AuthController(
                new SessionContext(), connections, new MessageContext());

            messages.setLocale(Locale.forLanguageTag("fi"));
            assertTrue(auth.register("owner", "owner@example.com", "password").success());
            assertTrue(packages.canWrite());
            assertTrue(packages.createRepository(1L, "repository").success());
            assertTrue(packages.addPackage(1L, 1L, "package", "description").success());
            assertTrue(packages.savePackageTranslation(1L, "Paketti", "Kuvaus").success());
            assertEquals("Paketti", packages.listPackages().items().get(0).getName());
            assertTrue(otherAuth.isGuest());

            auth.logout();
            messages.setLocale(Locale.ENGLISH);
            assertFalse(packages.canWrite());
            assertTrue(auth.login("owner", "password").success());
            assertEquals(Locale.forLanguageTag("fi"), messages.getLocale());
            assertTrue(packages.canWrite());
            assertTrue(otherAuth.isGuest());
            assertEquals("owner", auth.currentUsername());
        }
    }

    private static String databaseUrl() {
        return "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MariaDB;DATABASE_TO_LOWER=TRUE";
    }
}
