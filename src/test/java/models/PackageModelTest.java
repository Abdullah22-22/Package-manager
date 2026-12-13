package models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

class PackageModelTest {
    @Test
    void exposesConstructorArguments() {
        Package pkg = new Package(11L, 5L, "vim", "Vi IMproved");

        assertEquals(11L, pkg.getId());
        assertEquals(5L, pkg.getRepositoryId());
        assertEquals("vim", pkg.getName());
        assertEquals("Vi IMproved", pkg.getDescription());
    }

    @Test
    void keepsEmptyAndNullStringsAsGiven() {
        Package pkg = new Package(1L, 1L, "", null);

        assertEquals("", pkg.getName());
        assertNull(pkg.getDescription());
    }
}
