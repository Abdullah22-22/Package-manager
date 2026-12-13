import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import models.Repository;
import models.Users;
import services.RepositoryService;
import services.UsersService;

class RepositoryTest {
    @Test
    void testRepositoryCrud() throws Exception {
        try (java.sql.Connection connection = ConnectionTest.connect()) {
            UsersService usersService = new UsersService(connection);
            RepositoryService repositoryService = new RepositoryService(connection);
            long userId = 910001L;
            long repositoryId = 910001L;

            Users user = new Users(userId, "Repository Test User", "repository.test@example.com");
            Repository repository = new Repository(repositoryId, userId, "repository-test");
            Repository updatedRepository = new Repository(repositoryId, userId, "updated-repository-test");

            try {
                usersService.create(user);
                repositoryService.create(repository);

                Repository created = repositoryService.findById(repositoryId);
                Assertions.assertNotNull(created);
                Assertions.assertEquals(repository.getName(), created.getName());

                repositoryService.update(updatedRepository);
                Repository updated = repositoryService.findById(repositoryId);
                Assertions.assertNotNull(updated);
                Assertions.assertEquals(updatedRepository.getName(), updated.getName());
            } finally {
                repositoryService.delete(repositoryId);
                usersService.delete(userId);
            }

            Assertions.assertNull(repositoryService.findById(repositoryId));
        }
    }
}
