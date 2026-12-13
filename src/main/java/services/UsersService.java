package services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.Users;

public class UsersService extends JdbcService {
    public UsersService(Connection connection) { super(connection); }

    public void create(Users user) throws SQLException {
        String sql = "INSERT INTO users (id, username, email, created_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, user.getId());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getEmail());
            statement.setTimestamp(4, timestamp(user.getCreatedAt()));
            statement.executeUpdate();
        }
    }

    public Users findById(long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM users WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? fromResultSet(resultSet) : null;
            }
        }
    }

    public List<Users> findAll() throws SQLException {
        List<Users> users = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM users ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) users.add(fromResultSet(resultSet));
        }
        return users;
    }

    public void update(Users user) throws SQLException {
        String sql = "UPDATE users SET username = ?, email = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            statement.setLong(3, user.getId());
            statement.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException { deleteById(connection, "users", id); }

    private static Users fromResultSet(ResultSet resultSet) throws SQLException {
        return new Users(resultSet.getLong("id"), resultSet.getString("username"),
                resultSet.getString("email"));
    }
}
