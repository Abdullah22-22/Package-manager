package auth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    @Test
    void hashedPasswordMatchesTheOriginal() {
        String hash = PasswordHasher.hash("correct horse battery staple");

        assertTrue(PasswordHasher.matches("correct horse battery staple", hash));
    }

    @Test
    void samePasswordHashesDifferentlyEachTime() {
        String first = PasswordHasher.hash("same-password");
        String second = PasswordHasher.hash("same-password");

        assertNotEquals(first, second);
        assertTrue(PasswordHasher.matches("same-password", first));
        assertTrue(PasswordHasher.matches("same-password", second));
    }

    @Test
    void wrongPasswordDoesNotMatch() {
        String hash = PasswordHasher.hash("right-password");

        assertFalse(PasswordHasher.matches("wrong-password", hash));
    }

    @Test
    void hashNeverContainsThePlainPassword() {
        String hash = PasswordHasher.hash("secret123");

        assertFalse(hash.contains("secret123"));
    }

    @Test
    void blankPasswordIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(""));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash("   "));
    }

    @Test
    void malformedOrMissingHashDoesNotMatch() {
        assertFalse(PasswordHasher.matches("any", null));
        assertFalse(PasswordHasher.matches(null, PasswordHasher.hash("any")));
        assertFalse(PasswordHasher.matches("any", "not-a-hash"));
        assertFalse(PasswordHasher.matches("any", "a:b:c"));
    }
}
