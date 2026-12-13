package auth;

import java.util.Optional;

import models.Users;

public final class SessionContext {

    private static final SessionContext INSTANCE = new SessionContext();

    private Users currentUser;

    public SessionContext() {
    }

    public static SessionContext getInstance() {
        return INSTANCE;
    }

    public void login(Users user) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public Optional<Users> currentUser() {
        return Optional.ofNullable(currentUser);
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isGuest() {
        return currentUser == null;
    }

    public boolean owns(long ownerId) {
        return currentUser != null && currentUser.getId() == ownerId;
    }
}
