package services;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import models.Package;
import support.TestData;
import support.TestDatabase;

class PackageServiceTest {
    private static final long BASE = 920300L;

    @ParameterizedTest
    @CsvSource({"fi, Paketti, Suomenkielinen kuvaus", "ar, حزمة, وصف الحزمة", "ja, パッケージ, パッケージの説明"})
    void localizedReadsUseTranslationsWithoutChangingOriginals(String language, String name, String description)
            throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 60);
            data.repository(BASE + 60, BASE + 60);
            Package original = data.pkg(BASE + 60, BASE + 60);
            Package untranslated = data.pkg(BASE + 61, BASE + 60);
            Locale locale = Locale.forLanguageTag(language);

            data.packages.saveTranslation(original.getId(), locale, name, description);

            Package translated = data.packages.findById(original.getId(), locale);
            assertEquals(name, translated.getName());
            assertEquals(description, translated.getDescription());
            assertEquals(original.getRepositoryId(), translated.getRepositoryId());
            assertEquals(original.getName(), data.packages.findById(original.getId()).getName());
            assertEquals(original.getDescription(),
                data.packages.findById(original.getId(), Locale.ENGLISH).getDescription());
            assertEquals(untranslated.getDescription(),
                data.packages.findById(untranslated.getId(), locale).getDescription());
            List<Package> localized = data.packages.findAll(locale);
            assertEquals(name, localized.stream().filter(p -> p.getId() == original.getId())
                .findFirst().orElseThrow().getName());
            ServiceAssertions.assertSortedById(localized, Package::getId);
            assertNull(data.packages.findById(-1, locale));
        }
    }

    @Test
    void savingAgainUpdatesOnlyThatLanguageAndDeletingPackageRemovesTranslations() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 62);
            data.repository(BASE + 62, BASE + 62);
            Package original = data.pkg(BASE + 62, BASE + 62);
            Locale finnish = Locale.forLanguageTag("fi");
            data.packages.saveTranslation(original.getId(), finnish, "Vanha", "Vanha kuvaus");
            data.packages.saveTranslation(original.getId(), Locale.JAPANESE, "名前", "説明");
            data.packages.saveTranslation(original.getId(), Locale.forLanguageTag("fi-FI"), "Uusi", "Uusi kuvaus");

            assertEquals("Uusi", data.packages.findById(original.getId(), finnish).getName());
            assertEquals("Uusi kuvaus", data.packages.findById(original.getId(), finnish).getDescription());
            assertEquals("名前", data.packages.findById(original.getId(), Locale.JAPANESE).getName());

            data.packages.delete(original.getId());
            try (var statement = connection.prepareStatement(
                    "SELECT COUNT(*) FROM package_translation WHERE package_id = ?")) {
                statement.setLong(1, original.getId());
                try (var results = statement.executeQuery()) {
                    results.next();
                    assertEquals(0, results.getInt(1));
                }
            }
        }
    }

    @Test
    void createThenFindByIdReturnsTheSameValues() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 1);
            data.repository(BASE + 1, BASE + 1);
            Package pkg = data.pkg(BASE + 1, BASE + 1);

            Package found = data.packages.findById(BASE + 1);

            assertNotNull(found);
            assertEquals(pkg.getId(), found.getId());
            assertEquals(pkg.getRepositoryId(), found.getRepositoryId());
            assertEquals(pkg.getName(), found.getName());
            assertEquals(pkg.getDescription(), found.getDescription());
        }
    }

    @Test
    void findByIdReturnsNullForUnknownId() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertNull(new PackageService(connection).findById(BASE + 2));
        }
    }

    @Test
    void findAllReturnsRowsOrderedById() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 10);
            data.repository(BASE + 10, BASE + 10);
            data.pkg(BASE + 13, BASE + 10);
            data.pkg(BASE + 11, BASE + 10);
            data.pkg(BASE + 12, BASE + 10);

            List<Package> all = data.packages.findAll();

            assertEquals(List.of(BASE + 11, BASE + 12, BASE + 13),
                    ServiceAssertions.idsInRange(all, Package::getId, BASE, BASE + 99));
            ServiceAssertions.assertSortedById(all, Package::getId);
        }
    }

    @Test
    void updateChangesRepositoryNameAndDescription() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 21);
            data.repository(BASE + 21, BASE + 21);
            data.repository(BASE + 22, BASE + 21);
            data.pkg(BASE + 21, BASE + 21);

            data.packages.update(new Package(BASE + 21, BASE + 22, "renamed-package", "New description"));

            Package updated = data.packages.findById(BASE + 21);
            assertEquals(BASE + 22, updated.getRepositoryId());
            assertEquals("renamed-package", updated.getName());
            assertEquals("New description", updated.getDescription());
        }
    }

    @Test
    void updateOfUnknownIdChangesNothing() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 23);
            data.repository(BASE + 23, BASE + 23);

            data.packages.update(new Package(BASE + 23, BASE + 23, "ghost", "nothing"));

            assertNull(data.packages.findById(BASE + 23));
        }
    }

    @Test
    void deleteRemovesTheRow() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 31);
            data.repository(BASE + 31, BASE + 31);
            data.pkg(BASE + 31, BASE + 31);

            data.packages.delete(BASE + 31);

            assertNull(data.packages.findById(BASE + 31));
        }
    }

    @Test
    void deleteOfUnknownIdIsANoOp() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            new PackageService(connection).delete(BASE + 32);
        }
    }

    @Test
    void unknownRepositoryIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            assertThrows(SQLException.class,
                    () -> data.packages.create(new Package(BASE + 41, BASE + 41, "orphan", "No repository")));
        }
    }

    @Test
    void duplicateIdIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 42);
            data.repository(BASE + 42, BASE + 42);
            data.pkg(BASE + 42, BASE + 42);

            assertThrows(SQLException.class,
                    () -> data.packages.create(new Package(BASE + 42, BASE + 42, "another-name", "x")));
        }
    }

    @Test
    void duplicateNameIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 43);
            data.repository(BASE + 43, BASE + 43);
            Package pkg = data.pkg(BASE + 43, BASE + 43);

            assertThrows(SQLException.class,
                    () -> data.packages.create(new Package(BASE + 44, BASE + 43, pkg.getName(), "duplicate")));
        }
    }

    @Test
    void nullDescriptionIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 45);
            data.repository(BASE + 45, BASE + 45);

            assertThrows(SQLException.class,
                    () -> data.packages.create(new Package(BASE + 45, BASE + 45, "no-description", null)));
        }
    }

    @Test
    void longDescriptionsRoundTrip() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 46);
            data.repository(BASE + 46, BASE + 46);
            String description = "x".repeat(5000);

            data.packages.create(new Package(BASE + 46, BASE + 46, "long-description", description));
            data.cleanup(() -> data.packages.delete(BASE + 46));

            assertEquals(description, data.packages.findById(BASE + 46).getDescription());
        }
    }

    @Test
    void packageWithVersionsCannotBeDeleted() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 51);

            assertThrows(SQLException.class, () -> data.packages.delete(BASE + 51));
        }
    }
}
