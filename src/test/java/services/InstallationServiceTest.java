package services;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import models.Installation;
import support.TestData;
import support.TestDatabase;

class InstallationServiceTest {
    private static final long BASE = 920500L;

    @Test
    void createThenFindByIdReturnsTheSameValues() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 1);
            Installation installation = data.installation(BASE + 1, BASE + 1, BASE + 1);

            Installation found = data.installations.findById(BASE + 1);

            assertNotNull(found);
            assertEquals(installation.getId(), found.getId());
            assertEquals(installation.getUserId(), found.getUserId());
            assertEquals(installation.getVersionId(), found.getVersionId());
            assertEquals(installation.getInstalledAt().getTime(), found.getInstalledAt().getTime());
        }
    }

    @Test
    void findByIdReturnsNullForUnknownId() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertNull(new InstallationService(connection).findById(BASE + 2));
        }
    }

    @Test
    void findAllReturnsRowsOrderedById() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 10);
            data.installation(BASE + 13, BASE + 10, BASE + 10);
            data.installation(BASE + 11, BASE + 10, BASE + 10);
            data.installation(BASE + 12, BASE + 10, BASE + 10);

            List<Installation> all = data.installations.findAll();

            assertEquals(List.of(BASE + 11, BASE + 12, BASE + 13),
                    ServiceAssertions.idsInRange(all, Installation::getId, BASE, BASE + 99));
            ServiceAssertions.assertSortedById(all, Installation::getId);
        }
    }

    @Test
    void updateChangesUserVersionAndTimestamp() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 21);
            data.user(BASE + 22);
            data.version(BASE + 22, BASE + 21, 2.0);
            data.installation(BASE + 21, BASE + 21, BASE + 21);

            data.installations.update(new Installation(BASE + 21, BASE + 22, BASE + 22, TestData.MAY_2024));

            Installation updated = data.installations.findById(BASE + 21);
            assertEquals(BASE + 22, updated.getUserId());
            assertEquals(BASE + 22, updated.getVersionId());
            assertEquals(TestData.MAY_2024.getTime(), updated.getInstalledAt().getTime());
        }
    }

    @Test
    void updateOfUnknownIdChangesNothing() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 23);

            data.installations.update(new Installation(BASE + 23, BASE + 23, BASE + 23, TestData.MAY_2024));

            assertNull(data.installations.findById(BASE + 23));
        }
    }

    @Test
    void deleteRemovesTheRow() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 31);
            data.installation(BASE + 31, BASE + 31, BASE + 31);

            data.installations.delete(BASE + 31);

            assertNull(data.installations.findById(BASE + 31));
        }
    }

    @Test
    void deleteOfUnknownIdIsANoOp() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            new InstallationService(connection).delete(BASE + 32);
        }
    }

    @Test
    void unknownUserIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 41);

            assertThrows(SQLException.class,
                    () -> data.installations.create(new Installation(BASE + 41, BASE + 42, BASE + 41, TestData.APRIL_2024)));
        }
    }

    @Test
    void unknownVersionIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 43);

            assertThrows(SQLException.class,
                    () -> data.installations.create(new Installation(BASE + 43, BASE + 43, BASE + 43, TestData.APRIL_2024)));
        }
    }

    @Test
    void duplicateIdIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 44);
            data.installation(BASE + 44, BASE + 44, BASE + 44);

            assertThrows(SQLException.class,
                    () -> data.installations.create(new Installation(BASE + 44, BASE + 44, BASE + 44, TestData.MAY_2024)));
        }
    }

    @Test
    void sameUserMayInstallTheSameVersionTwice() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 45);
            data.installation(BASE + 45, BASE + 45, BASE + 45);
            data.installation(BASE + 46, BASE + 45, BASE + 45);

            assertNotNull(data.installations.findById(BASE + 45));
            assertNotNull(data.installations.findById(BASE + 46));
        }
    }
}
