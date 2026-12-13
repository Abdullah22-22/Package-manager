import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import models.Package;
import models.Repository;
import models.Users;
import services.PackageService;
import services.RepositoryService;
import services.UsersService;

class PackageTest {
    @Test
    void testPackageCrud() throws Exception {
        try (java.sql.Connection connection = ConnectionTest.connect()) {
            UsersService usersService = new UsersService(connection);
            RepositoryService repositoryService = new RepositoryService(connection);
            PackageService packageService = new PackageService(connection);
            long userId = 910002L;
            long repositoryId = 910002L;
            long packageId = 910002L;

            Users user = new Users(userId, "Package Test User", "package.test@example.com");
            Repository repository = new Repository(repositoryId, userId, "package-test-repository");
            Package packageModel = new Package(packageId, repositoryId, "package-test", "Package test description");
            Package updatedPackage = new Package(packageId, repositoryId, "updated-package-test", "Updated description");

            try {
                usersService.create(user);
                repositoryService.create(repository);
                packageService.create(packageModel);
                Package created = packageService.findById(packageId);
                Assertions.assertNotNull(created);
                Assertions.assertEquals(packageModel.getName(), created.getName());
                Assertions.assertEquals(packageModel.getDescription(), created.getDescription());

                packageService.update(updatedPackage);
                Package updated = packageService.findById(packageId);
                Assertions.assertNotNull(updated);
                Assertions.assertEquals(updatedPackage.getName(), updated.getName());
                Assertions.assertEquals(updatedPackage.getDescription(), updated.getDescription());
            } finally {
                packageService.delete(packageId);
                repositoryService.delete(repositoryId);
                usersService.delete(userId);
            }

            Assertions.assertNull(packageService.findById(packageId));
        }
    }
}
