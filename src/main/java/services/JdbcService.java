
package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

abstract class JdbcService {

    protected final Connection connection;

    protected JdbcService(Connection connection) {
        this.connection = connection;
    }

    protected static Timestamp timestamp(Date date) {
        return date == null ? null : new Timestamp(date.getTime());
    }

    protected static Date date(ResultSet resultSet, String column)
        throws SQLException {
        return resultSet.getTimestamp(column);
    }

    protected static void deleteById(
        Connection connection, String table, long id)
        throws SQLException {

        if (table == null) {
            throw new SQLException("Invalid table name");
        }

        String sql = switch (table) {
            case "dependency" ->
                "DELETE FROM dependency WHERE id = ?";
            case "installation" ->
                "DELETE FROM installation WHERE id = ?";
            case "`package`" ->
                "DELETE FROM `package` WHERE id = ?";
            case "repository" ->
                "DELETE FROM repository WHERE id = ?";
            case "users" ->
                "DELETE FROM users WHERE id = ?";
            case "version" ->
                "DELETE FROM version WHERE id = ?";
            default ->
                throw new SQLException("Invalid table name");
        };

        try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }
}
