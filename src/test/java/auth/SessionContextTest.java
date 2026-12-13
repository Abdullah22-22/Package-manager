package auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import models.Users;

class SessionContextTest {

    private final SessionContext session = SessionContext.getInstance();

    @BeforeEach
    @AfterEach
    void resetSession() {
        session.logout();
    }

    @Test
    void aFreshSessionIsAGuest() {
        assertTrue(session.isGuest());
        assertFalse(session.isLoggedIn());
        assertTrue(session.currentUser().isEmpty());
    }

    @Test
    void loginStoresTheCurrentUser() {
        session.login(new Users(7L, "abdul", "abdul@example.com"));

        assertTrue(session.isLoggedIn());
        assertFalse(session.isGuest());
        assertEquals("abdul", session.currentUser().orElseThrow().getUsername());
    }

    @Test
    void logoutClearsTheCurrentUser() {
        session.login(new Users(7L, "abdul", "abdul@example.com"));

        session.logout();

        assertTrue(session.isGuest());
        assertTrue(session.currentUser().isEmpty());
    }

    @Test
    void ownsMatchesOnlyTheCurrentUserId() {
        session.login(new Users(7L, "abdul", "abdul@example.com"));

        assertTrue(session.owns(7L));
        assertFalse(session.owns(8L));
    }

    @Test
    void aGuestOwnsNothing() {
        assertFalse(session.owns(7L));
    }

    @Test
    void loginRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> session.login(null));
    }
}
