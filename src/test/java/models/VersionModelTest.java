package models;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class VersionModelTest {
    @Test
    void exposesConstructorArguments() {
        Date releaseDate = new Date(1711929600000L);
        Version version = new Version(9L, 4L, 1.5, releaseDate);

        assertEquals(9L, version.getId());
        assertEquals(4L, version.getPackageId());
        assertEquals(1.5, version.getVersionNumber());
        assertSame(releaseDate, version.getReleaseDate());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 0.1, 1.0, 2.75, 999.999, -1.0, Double.MAX_VALUE})
    void storesVersionNumberExactly(double number) {
        assertEquals(number, new Version(1L, 1L, number, new Date()).getVersionNumber());
    }

    @Test
    void allowsNullReleaseDate() {
        assertNull(new Version(1L, 1L, 1.0, null).getReleaseDate());
    }
}
