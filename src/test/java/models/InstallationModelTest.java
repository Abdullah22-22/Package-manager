package models;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.Test;

class InstallationModelTest {
    @Test
    void exposesConstructorArguments() {
        Date installedAt = new Date(1711929600000L);
        Installation installation = new Installation(21L, 2L, 8L, installedAt);

        assertEquals(21L, installation.getId());
        assertEquals(2L, installation.getUserId());
        assertEquals(8L, installation.getVersionId());
        assertSame(installedAt, installation.getInstalledAt());
    }

    @Test
    void allowsNullInstalledAt() {
        assertNull(new Installation(1L, 1L, 1L, null).getInstalledAt());
    }
}
