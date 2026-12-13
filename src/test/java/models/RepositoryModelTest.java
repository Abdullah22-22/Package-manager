package models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

class RepositoryModelTest {
    @Test
    void exposesConstructorArguments() {
        Repository repository = new Repository(7L, 3L, "core");

        assertEquals(7L, repository.getId());
        assertEquals(3L, repository.getOwnerId());
        assertEquals("core", repository.getName());
    }

    @Test
    void acceptsNullNameAndZeroIds() {
        Repository repository = new Repository(0L, 0L, null);

        assertEquals(0L, repository.getId());
        assertEquals(0L, repository.getOwnerId());
        assertNull(repository.getName());
    }
}
