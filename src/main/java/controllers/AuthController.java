package controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

import auth.SessionContext;
import database.SetupHandler;
import database.ConnectionProvider;
import i18n.MessageContext;
import models.Users;
import services.AuthService;
import services.UsersService;

public class AuthController {

    private static final Logger LOGGER = Logger.getLogger(AuthController.class.getName());

    private final SessionContext session;
    private final ConnectionProvider connections;
    private final MessageContext messages;

    public AuthController(SessionContext session, ConnectionProvider connections, MessageContext messages) {
        this.session = session;
        this.connections = connections;
        this.messages = messages;
    }

    public boolean prepareDatabase() {
        try (Connection connection = connections.connect()) {
            SetupHandler.setup(connection);
            SetupHandler.seed(connection);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public QueryResult<Users> listUsers() {
        try (Connection connection = connections.connect()) {
            return new QueryResult<>(true, new UsersService(connection).findAll(), "");
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Could not load users", e);
            return new QueryResult<>(false, List.of(), messages.get("error.loadUsers"));
        }
    }

    public AuthResult login(String username, String password) {
        try (Connection connection = connections.connect()) {
            AuthService auth = new AuthService(connection);
            Optional<Users> found = auth.login(username, password);

            if (found.isEmpty()) {
                return new AuthResult(false, messages.get("error.loginFailed"));
            }

            Users user = found.get();
            session.login(user);
            applyLocale(auth.localeOf(user.getId()));
            return new AuthResult(true, messages.get("auth.welcome") + " " + user.getUsername());
        } catch (SQLException e) {
            return new AuthResult(false, messages.get("error.loadUsers") + " " + e.getMessage());
        }
    }

    public AuthResult register(String username, String email, String password) {
        try (Connection connection = connections.connect()) {
            Users user = new AuthService(connection)
                .register(username, email, password, messages.getLocale().getLanguage());

            session.login(user);
            return new AuthResult(true, messages.get("auth.welcome") + " " + user.getUsername());
        } catch (IllegalArgumentException e) {
            return new AuthResult(false, messages.get("error.blankField"));
        } catch (IllegalStateException e) {
            return new AuthResult(false, messages.get(e.getMessage()));
        } catch (SQLException e) {
            return new AuthResult(false, messages.get("error.loadUsers") + " " + e.getMessage());
        }
    }

    public AuthResult logout() {
        session.logout();
        return new AuthResult(true, messages.get("auth.loggedOut"));
    }

    public boolean rememberLanguage(String languageTag) {
        Optional<Users> user = session.currentUser();
        if (user.isEmpty()) {
            return false;
        }
        try (Connection connection = connections.connect()) {
            new AuthService(connection).updateLocale(user.get().getId(), languageTag);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean isGuest() {
        return session.isGuest();
    }

    public String currentUsername() {
        return session.currentUser().map(Users::getUsername).orElse("");
    }

    private void applyLocale(String languageTag) {
        if (languageTag != null && !languageTag.isBlank()) {
            messages.setLocale(Locale.forLanguageTag(languageTag));
        }
    }
}
