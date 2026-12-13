package controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import auth.SessionContext;
import i18n.MessageContext;
import models.Users;
import services.PackageService;
import support.TestDatabase;

class PackageControllerTest {

    private static final long OWNER = 970100L;
    private static final long STRANGER = 970200L;
    private static final long REPOSITORY = 970300L;
    private static final long PACKAGE = 970400L;

    private final SessionContext session = new SessionContext();
    private final MessageContext messages = new MessageContext();
    private final PackageController controller = new PackageController(session, TestDatabase::connect, messages);

    @BeforeEach
    void prepareData() throws SQLException {
        session.logout();
        try (Connection connection = TestDatabase.connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM `package` WHERE id = " + PACKAGE);
            statement.executeUpdate("DELETE FROM repository WHERE id = " + REPOSITORY);
            statement.executeUpdate("DELETE FROM users WHERE id IN (" + OWNER + ", " + STRANGER + ")");

            statement.executeUpdate("INSERT INTO users (id, username, email, created_at) VALUES ("
                + OWNER + ", 'acl-owner', 'acl-owner@example.com', NOW())");
            statement.executeUpdate("INSERT INTO users (id, username, email, created_at) VALUES ("
                + STRANGER + ", 'acl-stranger', 'acl-stranger@example.com', NOW())");
            statement.executeUpdate("INSERT INTO repository (id, owner_id, name) VALUES ("
                + REPOSITORY + ", " + OWNER + ", 'acl-repo')");
        }
    }

    @AfterEach
    void cleanUp() throws SQLException {
        session.logout();
        messages.setLocale(Locale.ENGLISH);
        try (Connection connection = TestDatabase.connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM `package` WHERE id = " + PACKAGE);
            statement.executeUpdate("DELETE FROM repository WHERE id = " + REPOSITORY);
            statement.executeUpdate("DELETE FROM users WHERE id IN (" + OWNER + ", " + STRANGER + ")");
        }
    }

    private void loginAs(long id, String username) {
        session.login(new Users(id, username, username + "@example.com"));
    }

    @Test
    void aGuestCanBrowsePackagesAndRepositories() {
        assertTrue(controller.listPackages().success());
        assertTrue(controller.listRepositories().success());
        assertFalse(controller.canWrite());
    }

    @Test
    void aGuestCannotAddAPackage() throws SQLException {
        AuthResult result = controller.addPackage(PACKAGE, REPOSITORY, "name", "description");

        assertFalse(result.success());
        assertPackageMissing();
    }

    @Test
    void aGuestCannotCreateARepository() {
        assertFalse(controller.createRepository(REPOSITORY + 1, "guest-repo").success());
    }

    @Test
    void aGuestCannotRemoveAPackage() {
        assertFalse(controller.removePackage(PACKAGE).success());
    }

    @Test
    void theOwnerCanAddAPackage() throws SQLException {
        loginAs(OWNER, "acl-owner");

        AuthResult result = controller.addPackage(PACKAGE, REPOSITORY, "acl-package", "description");

        assertTrue(result.success(), result.message());
        assertPackageExists();
        assertTrue(controller.canWrite());
    }

    @Test
    void someoneElseCannotAddToARepositoryTheyDoNotOwn() throws SQLException {
        loginAs(STRANGER, "acl-stranger");

        AuthResult result = controller.addPackage(PACKAGE, REPOSITORY, "acl-package", "description");

        assertFalse(result.success());
        assertPackageMissing();
    }

    @Test
    void someoneElseCannotRemoveAPackageTheyDoNotOwn() throws SQLException {
        loginAs(OWNER, "acl-owner");
        controller.addPackage(PACKAGE, REPOSITORY, "acl-package", "description");

        session.logout();
        loginAs(STRANGER, "acl-stranger");
        AuthResult result = controller.removePackage(PACKAGE);

        assertFalse(result.success());
        assertPackageExists();
    }

    @Test
    void theOwnerCanRemoveTheirOwnPackage() throws SQLException {
        loginAs(OWNER, "acl-owner");
        controller.addPackage(PACKAGE, REPOSITORY, "acl-package", "description");

        assertTrue(controller.removePackage(PACKAGE).success());
        assertPackageMissing();
    }

    @Test
    void addingToAnUnknownRepositoryIsRejected() throws SQLException {
        loginAs(OWNER, "acl-owner");

        assertFalse(controller.addPackage(PACKAGE, -1L, "acl-package", "description").success());
        assertPackageMissing();
    }

    @Test
    void blankPackageFieldsAreRejected() throws SQLException {
        loginAs(OWNER, "acl-owner");

        assertFalse(controller.addPackage(PACKAGE, REPOSITORY, "", "description").success());
        assertFalse(controller.addPackage(PACKAGE, REPOSITORY, "name", "  ").success());
        assertPackageMissing();
    }

    @Test
    void removingAnUnknownPackageIsRejected() {
        loginAs(OWNER, "acl-owner");

        assertFalse(controller.removePackage(-1L).success());
    }

    @Test
    void ownerCanSaveAndBrowseTranslationsInTheSelectedLanguage() throws SQLException {
        loginAs(OWNER, "acl-owner");
        controller.addPackage(PACKAGE, REPOSITORY, "acl-package", "Original description");
        messages.setLocale(Locale.forLanguageTag("fi"));

        assertTrue(controller.savePackageTranslation(PACKAGE, "  Paketti  ", "  Kuvaus  ").success());
        var translated = controller.listPackages().items().stream().filter(p -> p.getId() == PACKAGE)
            .findFirst().orElseThrow();
        assertEquals("Paketti", translated.getName());
        assertEquals("Kuvaus", translated.getDescription());

        messages.setLocale(Locale.ENGLISH);
        assertEquals("acl-package", controller.listPackages().items().stream().filter(p -> p.getId() == PACKAGE)
            .findFirst().orElseThrow().getName());
    }

    @Test
    void translationWritesRequireOwnershipAndValidContent() throws SQLException {
        loginAs(OWNER, "acl-owner");
        controller.addPackage(PACKAGE, REPOSITORY, "acl-package", "Original description");
        assertFalse(controller.savePackageTranslation(PACKAGE, " ", "description").success());
        assertFalse(controller.savePackageTranslation(PACKAGE, "name", " ").success());
        assertFalse(controller.savePackageTranslation(-1, "name", "description").success());

        loginAs(STRANGER, "acl-stranger");
        assertFalse(controller.savePackageTranslation(PACKAGE, "name", "description").success());
        session.logout();
        assertFalse(controller.savePackageTranslation(PACKAGE, "name", "description").success());
        try (Connection connection = TestDatabase.connect()) {
            assertEquals("acl-package", new PackageService(connection).findById(PACKAGE, Locale.ENGLISH).getName());
        }
    }

    private void assertPackageExists() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertNotNull(new PackageService(connection).findById(PACKAGE));
        }
    }

    private void assertPackageMissing() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertNull(new PackageService(connection).findById(PACKAGE));
        }
    }
}
