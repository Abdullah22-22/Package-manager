package models;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.Test;

class DependencyModelTest {
    @Test
    void exposesConstructorArguments() {
        Date createdAt = new Date(1711929600000L);
        Dependency dependency = new Dependency(31L, 8L, 9L, createdAt);

        assertEquals(31L, dependency.getId());
        assertEquals(8L, dependency.getVersionId());
        assertEquals(9L, dependency.getDependsOnVersionId());
        assertSame(createdAt, dependency.getCreatedAt());
    }

    @Test
    void aVersionMayDependOnItself() {
        Dependency dependency = new Dependency(1L, 8L, 8L, new Date());

        assertEquals(dependency.getVersionId(), dependency.getDependsOnVersionId());
    }

    @Test
    void allowsNullCreatedAt() {
        assertNull(new Dependency(1L, 1L, 2L, null).getCreatedAt());
    }
}
