package services;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import models.Repository;
import support.TestData;
import support.TestDatabase;

class RepositoryServiceTest {
    private static final long BASE = 920200L;

    @Test
    void createThenFindByIdReturnsTheSameValues() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 1);
            Repository repository = data.repository(BASE + 1, BASE + 1);

            Repository found = data.repositories.findById(BASE + 1);

            assertNotNull(found);
            assertEquals(repository.getId(), found.getId());
            assertEquals(repository.getOwnerId(), found.getOwnerId());
            assertEquals(repository.getName(), found.getName());
        }
    }

    @Test
    void findByIdReturnsNullForUnknownId() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertNull(new RepositoryService(connection).findById(BASE + 2));
        }
    }

    @Test
    void findAllReturnsRowsOrderedById() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 10);
            data.repository(BASE + 13, BASE + 10);
            data.repository(BASE + 11, BASE + 10);
            data.repository(BASE + 12, BASE + 10);

            List<Repository> all = data.repositories.findAll();

            assertEquals(List.of(BASE + 11, BASE + 12, BASE + 13),
                    ServiceAssertions.idsInRange(all, Repository::getId, BASE, BASE + 99));
            ServiceAssertions.assertSortedById(all, Repository::getId);
        }
    }

    @Test
    void updateChangesOwnerAndName() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 21);
            data.user(BASE + 22);
            data.repository(BASE + 21, BASE + 21);

            data.repositories.update(new Repository(BASE + 21, BASE + 22, "renamed-repository"));

            Repository updated = data.repositories.findById(BASE + 21);
            assertEquals(BASE + 22, updated.getOwnerId());
            assertEquals("renamed-repository", updated.getName());
        }
    }

    @Test
    void updateOfUnknownIdChangesNothing() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 23);

            data.repositories.update(new Repository(BASE + 23, BASE + 23, "ghost"));

            assertNull(data.repositories.findById(BASE + 23));
        }
    }

    @Test
    void deleteRemovesTheRow() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 31);
            data.repository(BASE + 31, BASE + 31);

            data.repositories.delete(BASE + 31);

            assertNull(data.repositories.findById(BASE + 31));
        }
    }

    @Test
    void deleteOfUnknownIdIsANoOp() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            new RepositoryService(connection).delete(BASE + 32);
        }
    }

    @Test
    void unknownOwnerIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            assertThrows(SQLException.class,
                    () -> data.repositories.create(new Repository(BASE + 41, BASE + 41, "orphan")));
            assertNull(data.repositories.findById(BASE + 41));
        }
    }

    @Test
    void duplicateIdIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 42);
            data.repository(BASE + 42, BASE + 42);

            assertThrows(SQLException.class,
                    () -> data.repositories.create(new Repository(BASE + 42, BASE + 42, "another-name")));
        }
    }

    @Test
    void duplicateNameIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 43);
            Repository repository = data.repository(BASE + 43, BASE + 43);

            assertThrows(SQLException.class,
                    () -> data.repositories.create(new Repository(BASE + 44, BASE + 43, repository.getName())));
        }
    }

    @Test
    void repositoryWithPackagesCannotBeDeleted() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 51);
            data.repository(BASE + 51, BASE + 51);
            data.pkg(BASE + 51, BASE + 51);

            assertThrows(SQLException.class, () -> data.repositories.delete(BASE + 51));
        }
    }
}
