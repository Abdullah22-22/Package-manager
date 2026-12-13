
package validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InputValidatorTest {

    @Test
    void acceptsValidEmails() {
        assertTrue(InputValidator.isValidEmail("user@example.com"));
        assertTrue(InputValidator.isValidEmail("user.name@example.co.uk"));
        assertTrue(InputValidator.isValidEmail("user+test@example.com"));
    }

    @Test
    void rejectsNullAndBlankEmails() {
        assertFalse(InputValidator.isValidEmail(null));
        assertFalse(InputValidator.isValidEmail(""));
        assertFalse(InputValidator.isValidEmail("   "));
    }

    @Test
    void rejectsInvalidEmailStructure() {
        assertFalse(InputValidator.isValidEmail("userexample.com"));
        assertFalse(InputValidator.isValidEmail("@example.com"));
        assertFalse(InputValidator.isValidEmail("user@@example.com"));
        assertFalse(InputValidator.isValidEmail("user@example"));
        assertFalse(InputValidator.isValidEmail("user@.com"));
        assertFalse(InputValidator.isValidEmail("user@example."));
    }

    @Test
    void rejectsWhitespaceInEmails() {
        assertFalse(InputValidator.isValidEmail("user name@example.com"));
        assertFalse(InputValidator.isValidEmail("user\t@example.com"));
        assertFalse(InputValidator.isValidEmail("user\n@example.com"));
        assertFalse(InputValidator.isValidEmail("user\r@example.com"));
        assertFalse(InputValidator.isValidEmail("user\f@example.com"));
        assertFalse(InputValidator.isValidEmail("user\u000B@example.com"));
    }

    @Test
    void validatesGeneralInput() {
        assertTrue(InputValidator.isValidInput("Package"));
        assertFalse(InputValidator.isValidInput(null));
        assertFalse(InputValidator.isValidInput(""));
        assertFalse(InputValidator.isValidInput("   "));
    }

    @Test
    void sanitizesInput() {
        assertEquals("", InputValidator.sanitize(null));
        assertEquals("Package", InputValidator.sanitize(" Package "));
    }

    @Test
    void validatesRepositoryName() {
        assertTrue(InputValidator.isValidRepositoryName("Repository"));
        assertFalse(InputValidator.isValidRepositoryName(""));
    }

    @Test
    void validatesPackage() {
        assertTrue(InputValidator.isValidPackage("Package", "Description"));
        assertFalse(InputValidator.isValidPackage("", "Description"));
        assertFalse(InputValidator.isValidPackage("Package", ""));
    }

    @Test
    void validatesVersion() {
        java.util.Date date = new java.util.Date();

        assertTrue(InputValidator.isValidVersion(1.0, date));
        assertTrue(InputValidator.isValidVersion(0.0, date));
        assertFalse(InputValidator.isValidVersion(-1.0, date));
        assertFalse(InputValidator.isValidVersion(1.0, null));
    }
}
