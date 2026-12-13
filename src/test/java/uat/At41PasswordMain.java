package uat;

import models.Users;
import services.AuthService;
import services.UsersService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class At41PasswordMain {

    private static final String SHARED_PASSWORD = "Shared-Uat-2026!";

    public static void main(String[] args) throws Exception {
        try (Connection connection = database.Connection.connect()) {
            System.out.println("Connected to: " + connection.getMetaData().getURL());

            AuthService auth = new AuthService(connection);
            UsersService users = new UsersService(connection);

            Users one = auth.register("uat_pw_one", "uat.pw.one@example.com", SHARED_PASSWORD, "en");
            Users two = auth.register("uat_pw_two", "uat.pw.two@example.com", SHARED_PASSWORD, "en");

            String hashOne = hashOf(connection, one.getId());
            String hashTwo = hashOf(connection, two.getId());

            check("password not stored in plaintext",
                !SHARED_PASSWORD.equals(hashOne) && !hashOne.contains(SHARED_PASSWORD));
            check("same password produces different hashes (salted)",
                !hashOne.equals(hashTwo));
            check("hash is long enough to be a real digest", hashOne.length() >= 32);

            check("correct password authenticates user one",
                auth.login("uat_pw_one", SHARED_PASSWORD).isPresent());
            check("correct password authenticates user two",
                auth.login("uat_pw_two", SHARED_PASSWORD).isPresent());
            check("wrong password is rejected",
                auth.login("uat_pw_one", "Wrong-Password-2026!").isEmpty());

            users.delete(one.getId());
            users.delete(two.getId());
            check("test accounts removed", users.findById(one.getId()) == null
                && users.findById(two.getId()) == null);

            System.out.println("AT-41 finished. Hashes were compared, never printed.");
        }
    }

    private static String hashOf(Connection connection, long id) throws Exception {
        try (PreparedStatement statement =
                 connection.prepareStatement("SELECT password_hash FROM users WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getString("password_hash") : "";
            }
        }
    }

    private static void check(String label, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + label);
    }
}
