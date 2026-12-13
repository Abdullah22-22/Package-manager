package services;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import models.Version;
import support.TestData;
import support.TestDatabase;

class VersionServiceTest {
    private static final long BASE = 920400L;

    @Test
    void createThenFindByIdReturnsTheSameValues() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            Version version = data.versionChain(BASE + 1);

            Version found = data.versions.findById(BASE + 1);

            assertNotNull(found);
            assertEquals(version.getId(), found.getId());
            assertEquals(version.getPackageId(), found.getPackageId());
            assertEquals(version.getVersionNumber(), found.getVersionNumber());
            assertEquals(toLocalDate(version.getReleaseDate()), toLocalDate(found.getReleaseDate()));
        }
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 1.0, 2.5, 10.25, 123.456})
    void versionNumberRoundTrips(double number) throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 2);
            data.repository(BASE + 2, BASE + 2);
            data.pkg(BASE + 2, BASE + 2);
            data.version(BASE + 2, BASE + 2, number);

            assertEquals(number, data.versions.findById(BASE + 2).getVersionNumber(), 1e-9);
        }
    }

    @Test
    void findByIdReturnsNullForUnknownId() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertNull(new VersionService(connection).findById(BASE + 3));
        }
    }

    @Test
    void findAllReturnsRowsOrderedById() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 10);
            data.repository(BASE + 10, BASE + 10);
            data.pkg(BASE + 10, BASE + 10);
            data.version(BASE + 13, BASE + 10, 3.0);
            data.version(BASE + 11, BASE + 10, 1.0);
            data.version(BASE + 12, BASE + 10, 2.0);

            List<Version> all = data.versions.findAll();

            assertEquals(List.of(BASE + 11, BASE + 12, BASE + 13),
                    ServiceAssertions.idsInRange(all, Version::getId, BASE, BASE + 99));
            ServiceAssertions.assertSortedById(all, Version::getId);
        }
    }

    @Test
    void updateChangesPackageNumberAndReleaseDate() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 21);
            data.repository(BASE + 21, BASE + 21);
            data.pkg(BASE + 21, BASE + 21);
            data.pkg(BASE + 22, BASE + 21);
            data.version(BASE + 21, BASE + 21, 1.0);
            Date newRelease = java.sql.Date.valueOf("2024-05-02");

            data.versions.update(new Version(BASE + 21, BASE + 22, 2.0, newRelease));

            Version updated = data.versions.findById(BASE + 21);
            assertEquals(BASE + 22, updated.getPackageId());
            assertEquals(2.0, updated.getVersionNumber());
            assertEquals(LocalDate.of(2024, 5, 2), toLocalDate(updated.getReleaseDate()));
        }
    }

    @Test
    void updateOfUnknownIdChangesNothing() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 23);
            data.repository(BASE + 23, BASE + 23);
            data.pkg(BASE + 23, BASE + 23);

            data.versions.update(new Version(BASE + 23, BASE + 23, 9.9, java.sql.Date.valueOf("2024-01-01")));

            assertNull(data.versions.findById(BASE + 23));
        }
    }

    @Test
    void deleteRemovesTheRow() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 31);

            data.versions.delete(BASE + 31);

            assertNull(data.versions.findById(BASE + 31));
        }
    }

    @Test
    void deleteOfUnknownIdIsANoOp() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            new VersionService(connection).delete(BASE + 32);
        }
    }

    @Test
    void unknownPackageIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            assertThrows(SQLException.class,
                    () -> data.versions.create(new Version(BASE + 41, BASE + 41, 1.0, java.sql.Date.valueOf("2024-01-01"))));
        }
    }

    @Test
    void duplicateIdIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 42);

            assertThrows(SQLException.class,
                    () -> data.versions.create(new Version(BASE + 42, BASE + 42, 2.0, java.sql.Date.valueOf("2024-01-01"))));
        }
    }

    @Test
    void samePackageMayHaveManyVersionNumbers() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 43);
            data.version(BASE + 44, BASE + 43, 1.0);

            assertEquals(data.versions.findById(BASE + 43).getVersionNumber(),
                    data.versions.findById(BASE + 44).getVersionNumber());
        }
    }

    @Test
    void versionThatIsInstalledCannotBeDeleted() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 51);
            data.installation(BASE + 51, BASE + 51, BASE + 51);

            assertThrows(SQLException.class, () -> data.versions.delete(BASE + 51));
        }
    }

    private static LocalDate toLocalDate(Date date) {
        return new java.sql.Date(date.getTime()).toLocalDate();
    }
}
