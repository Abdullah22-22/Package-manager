import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import models.Users;
import support.TestData;
import support.TestDatabase;

class UserTest {
    @Test
    void testUserCreation() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            Users created = data.user(880_001L);

            Users stored = data.users.findById(created.getId());

            assertNotNull(stored);
            assertEquals(created.getId(), stored.getId());
            assertEquals(created.getUsername(), stored.getUsername());
            assertEquals(created.getEmail(), stored.getEmail());
        }
    }

    @Test
    void testUserUpdate() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            Users created = data.user(880_002L);
            Users updated = new Users(created.getId(), "Janne Seppä", "janne.seppä@example.com");

            data.users.update(updated);

            Users stored = data.users.findById(created.getId());
            assertNotNull(stored);
            assertEquals(created.getId(), stored.getId());
            assertEquals(updated.getUsername(), stored.getUsername());
            assertEquals(updated.getEmail(), stored.getEmail());
        }
    }

    @Test
    void testDeleteUser() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            Users created = data.user(880_003L);

            assertNotNull(data.users.findById(created.getId()));
            data.users.delete(created.getId());

            assertNull(data.users.findById(created.getId()));
        }
    }
}
