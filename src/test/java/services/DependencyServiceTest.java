package services;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import models.Dependency;
import support.TestData;
import support.TestDatabase;

class DependencyServiceTest {
    private static final long BASE = 920600L;

    @Test
    void createThenFindByIdReturnsTheSameValues() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 1);
            data.version(BASE + 2, BASE + 1, 2.0);
            Dependency dependency = data.dependency(BASE + 1, BASE + 1, BASE + 2);

            Dependency found = data.dependencies.findById(BASE + 1);

            assertNotNull(found);
            assertEquals(dependency.getId(), found.getId());
            assertEquals(dependency.getVersionId(), found.getVersionId());
            assertEquals(dependency.getDependsOnVersionId(), found.getDependsOnVersionId());
            assertEquals(dependency.getCreatedAt().getTime(), found.getCreatedAt().getTime());
        }
    }

    @Test
    void findByIdReturnsNullForUnknownId() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertNull(new DependencyService(connection).findById(BASE + 3));
        }
    }

    @Test
    void findAllReturnsRowsOrderedById() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 10);
            data.dependency(BASE + 13, BASE + 10, BASE + 10);
            data.dependency(BASE + 11, BASE + 10, BASE + 10);
            data.dependency(BASE + 12, BASE + 10, BASE + 10);

            List<Dependency> all = data.dependencies.findAll();

            assertEquals(List.of(BASE + 11, BASE + 12, BASE + 13),
                    ServiceAssertions.idsInRange(all, Dependency::getId, BASE, BASE + 99));
            ServiceAssertions.assertSortedById(all, Dependency::getId);
        }
    }

    @Test
    void updateReversesTheDirectionAndChangesTimestamp() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 21);
            data.version(BASE + 22, BASE + 21, 2.0);
            data.dependency(BASE + 21, BASE + 21, BASE + 22);

            data.dependencies.update(new Dependency(BASE + 21, BASE + 22, BASE + 21, TestData.MAY_2024));

            Dependency updated = data.dependencies.findById(BASE + 21);
            assertEquals(BASE + 22, updated.getVersionId());
            assertEquals(BASE + 21, updated.getDependsOnVersionId());
            assertEquals(TestData.MAY_2024.getTime(), updated.getCreatedAt().getTime());
        }
    }

    @Test
    void updateOfUnknownIdChangesNothing() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 23);

            data.dependencies.update(new Dependency(BASE + 23, BASE + 23, BASE + 23, TestData.MAY_2024));

            assertNull(data.dependencies.findById(BASE + 23));
        }
    }

    @Test
    void deleteRemovesTheRow() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 31);
            data.dependency(BASE + 31, BASE + 31, BASE + 31);

            data.dependencies.delete(BASE + 31);

            assertNull(data.dependencies.findById(BASE + 31));
        }
    }

    @Test
    void deleteOfUnknownIdIsANoOp() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            new DependencyService(connection).delete(BASE + 32);
        }
    }

    @Test
    void unknownVersionIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 41);

            assertThrows(SQLException.class,
                    () -> data.dependencies.create(new Dependency(BASE + 41, BASE + 42, BASE + 41, TestData.APRIL_2024)));
        }
    }

    @Test
    void unknownDependsOnVersionIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 43);

            assertThrows(SQLException.class,
                    () -> data.dependencies.create(new Dependency(BASE + 43, BASE + 43, BASE + 44, TestData.APRIL_2024)));
        }
    }

    @Test
    void duplicateIdIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 45);
            data.dependency(BASE + 45, BASE + 45, BASE + 45);

            assertThrows(SQLException.class,
                    () -> data.dependencies.create(new Dependency(BASE + 45, BASE + 45, BASE + 45, TestData.MAY_2024)));
        }
    }

    @Test
    void dependedOnVersionCannotBeDeleted() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(BASE + 51);
            data.version(BASE + 52, BASE + 51, 2.0);
            data.dependency(BASE + 51, BASE + 51, BASE + 52);

            assertThrows(SQLException.class, () -> data.versions.delete(BASE + 52));
        }
    }
}
