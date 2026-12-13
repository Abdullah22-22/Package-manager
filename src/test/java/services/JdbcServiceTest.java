package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import models.Users;
import support.TestData;
import support.TestDatabase;

class JdbcServiceTest {
    private static final long ID = 920700L;

    @Test
    void constructorKeepsTheConnection() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            JdbcService service = new JdbcService(connection) { };

            assertSame(connection, service.connection);
        }
    }

    @Test
    void timestampOfNullIsNull() {
        assertNull(JdbcService.timestamp(null));
    }

    @Test
    void timestampKeepsTheInstant() {
        Date date = new Date(1711929600123L);

        Timestamp timestamp = JdbcService.timestamp(date);

        assertNotNull(timestamp);
        assertEquals(date.getTime(), timestamp.getTime());
    }

    @Test
    void dateReadsATimestampColumn() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.versionChain(ID);
            data.installation(ID, ID, ID);

            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT installed_at FROM installation WHERE id = ?")) {
                statement.setLong(1, ID);
                try (ResultSet resultSet = statement.executeQuery()) {
                    resultSet.next();
                    Date read = JdbcService.date(resultSet, "installed_at");

                    assertEquals(TestData.APRIL_2024.getTime(), read.getTime());
                }
            }
        }
    }

    @Test
    void dateOfANullColumnIsNull() throws SQLException {
        try (Connection connection = TestDatabase.connect();
             PreparedStatement statement = connection.prepareStatement("SELECT NULL AS created_at");
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();

            assertNull(JdbcService.date(resultSet, "created_at"));
        }
    }

    @Test
    void deleteByIdRemovesExactlyThatRow() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            data.user(ID + 1);
            data.user(ID + 2);

            JdbcService.deleteById(connection, "users", ID + 1);

            assertNull(data.users.findById(ID + 1));
            assertNotNull(data.users.findById(ID + 2));
        }
    }

    @Test
    void deleteByIdOfUnknownIdIsANoOp() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            JdbcService.deleteById(connection, "users", ID + 3);
        }
    }

    @Test
    void deleteByIdOfUnknownTableFails() throws SQLException {
        try (Connection connection = TestDatabase.connect()) {
            assertThrows(SQLException.class, () -> JdbcService.deleteById(connection, "no_such_table", 1L));
        }
    }

    @Test
    void deleteByIdOfClosedConnectionFails() throws SQLException {
        Connection connection = TestDatabase.connect();
        connection.close();

        assertThrows(SQLException.class, () -> JdbcService.deleteById(connection, "users", 1L));
    }

    @Test
    void subclassesShareTheHelpers() throws SQLException {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            Users user = data.user(ID + 4);

            new UsersService(connection).delete(user.getId());

            assertNull(data.users.findById(user.getId()));
        }
    }
}
