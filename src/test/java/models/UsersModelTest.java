package models;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.Test;

class UsersModelTest {
    @Test
    void exposesConstructorArguments() {
        Users user = new Users(42L, "alice", "alice@example.com");

        assertEquals(42L, user.getId());
        assertEquals("alice", user.getUsername());
        assertEquals("alice@example.com", user.getEmail());
    }

    @Test
    void createdAtIsStampedAtConstructionTime() {
        Date before = new Date();
        Users user = new Users(1L, "bob", "bob@example.com");
        Date after = new Date();

        assertNotNull(user.getCreatedAt());
        assertFalse(user.getCreatedAt().before(before));
        assertFalse(user.getCreatedAt().after(after));
    }

    @Test
    void createdAtIsStableForTheSameInstance() {
        Users user = new Users(1L, "bob", "bob@example.com");

        assertSame(user.getCreatedAt(), user.getCreatedAt());
    }

    @Test
    void acceptsNullStringsAndExtremeIds() {
        Users user = new Users(Long.MIN_VALUE, null, null);

        assertEquals(Long.MIN_VALUE, user.getId());
        assertNull(user.getUsername());
        assertNull(user.getEmail());
        assertEquals(Long.MAX_VALUE, new Users(Long.MAX_VALUE, "", "").getId());
    }
}
