package services;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import models.Users;
import support.TestData;
import support.TestDatabase;

class UsersServiceTest {
    private static final long BASE = 920100L;

    @Test
    void createThenFindByIdReturnsTheSameValues() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            Users user = data.user(BASE + 1);

            Users found = data.users.findById(BASE + 1);

            assertNotNull(found);
            assertEquals(user.getId(), found.getId());
            assertEquals(user.getUsername(), found.getUsername());
            assertEquals(user.getEmail(), found.getEmail());
            assertNotNull(found.getCreatedAt());
        }
    }

    @Test
    void findByIdReturnsNullForUnknownId() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertNull(new UsersService(connection).findById(BASE + 2));
        }
    }

    @Test
    void findAllReturnsRowsOrderedById() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 13);
            data.user(BASE + 11);
            data.user(BASE + 12);

            List<Users> all = data.users.findAll();

            assertEquals(List.of(BASE + 11, BASE + 12, BASE + 13), ServiceAssertions.idsInRange(all, Users::getId, BASE, BASE + 99));
            ServiceAssertions.assertSortedById(all, Users::getId);
            assertEquals("user-" + (BASE + 12), all.stream()
                    .filter(user -> user.getId() == BASE + 12).findFirst().orElseThrow().getUsername());
        }
    }

    @Test
    void updateChangesUsernameAndEmail() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 21);

            data.users.update(new Users(BASE + 21, "renamed", "renamed@example.com"));

            Users updated = data.users.findById(BASE + 21);
            assertEquals("renamed", updated.getUsername());
            assertEquals("renamed@example.com", updated.getEmail());
        }
    }

    @Test
    void updateOfUnknownIdChangesNothing() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.users.update(new Users(BASE + 22, "ghost", "ghost@example.com"));

            assertNull(data.users.findById(BASE + 22));
        }
    }

    @Test
    void deleteRemovesTheRow() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 31);

            data.users.delete(BASE + 31);

            assertNull(data.users.findById(BASE + 31));
        }
    }

    @Test
    void deleteOfUnknownIdIsANoOp() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            new UsersService(connection).delete(BASE + 32);
        }
    }

    @Test
    void duplicateIdIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 41);

            assertThrows(SQLException.class,
                    () -> data.users.create(new Users(BASE + 41, "other", "other@example.com")));
        }
    }

    @Test
    void duplicateUsernameIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            Users user = data.user(BASE + 42);

            assertThrows(SQLException.class,
                    () -> data.users.create(new Users(BASE + 43, user.getUsername(), "unique@example.com")));
            assertNull(data.users.findById(BASE + 43));
        }
    }

    @Test
    void duplicateEmailIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            Users user = data.user(BASE + 44);

            assertThrows(SQLException.class,
                    () -> data.users.create(new Users(BASE + 45, "unique-name", user.getEmail())));
        }
    }

    @Test
    void nullUsernameIsRejected() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            assertThrows(SQLException.class,
                    () -> data.users.create(new Users(BASE + 46, null, "null-name@example.com")));
        }
    }

    @Test
    void userThatOwnsARepositoryCannotBeDeleted() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(BASE + 51);
            data.repository(BASE + 51, BASE + 51);

            assertThrows(SQLException.class, () -> data.users.delete(BASE + 51));
            assertNotNull(data.users.findById(BASE + 51));
        }
    }
}
