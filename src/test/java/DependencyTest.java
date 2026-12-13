import java.util.Date;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import models.Dependency;
import models.Package;
import models.Repository;
import models.Users;
import models.Version;
import services.DependencyService;
import services.PackageService;
import services.RepositoryService;
import services.UsersService;
import services.VersionService;

class DependencyTest {
    @Test
    void testDependencyCrud() throws Exception {
        try (java.sql.Connection connection = ConnectionTest.connect()) {
            UsersService usersService = new UsersService(connection);
            RepositoryService repositoryService = new RepositoryService(connection);
            PackageService packageService = new PackageService(connection);
            VersionService versionService = new VersionService(connection);
            DependencyService dependencyService = new DependencyService(connection);
            long userId = 910005L;
            long repositoryId = 910005L;
            long packageId = 910005L;
            long versionId = 910005L;
            long dependencyVersionId = 910006L;
            long dependencyId = 910005L;
            Date createdAt = new Date(1711929600000L);
            Date updatedCreatedAt = new Date(1714608000000L);

            Users user = new Users(userId, "Dependency Test User", "dependency.test@example.com");
            Repository repository = new Repository(repositoryId, userId, "dependency-test-repository");
            Package packageModel = new Package(packageId, repositoryId, "dependency-test", "Dependency test package");
            Version version = new Version(versionId, packageId, 1.0, new java.sql.Date(1711929600000L));
            Version dependencyVersion = new Version(dependencyVersionId, packageId, 2.0, new java.sql.Date(1714608000000L));
            Dependency dependency = new Dependency(dependencyId, versionId, dependencyVersionId, createdAt);
            Dependency updatedDependency = new Dependency(dependencyId, dependencyVersionId, versionId, updatedCreatedAt);

            try {
                usersService.create(user);
                repositoryService.create(repository);
                packageService.create(packageModel);
                versionService.create(version);
                versionService.create(dependencyVersion);
                dependencyService.create(dependency);

                Dependency created = dependencyService.findById(dependencyId);
                Assertions.assertNotNull(created);
                Assertions.assertEquals(dependency.getVersionId(), created.getVersionId());
                Assertions.assertEquals(dependency.getDependsOnVersionId(), created.getDependsOnVersionId());
                Assertions.assertEquals(dependency.getCreatedAt(), created.getCreatedAt());

                dependencyService.update(updatedDependency);
                Dependency updated = dependencyService.findById(dependencyId);
                Assertions.assertNotNull(updated);
                Assertions.assertEquals(updatedDependency.getVersionId(), updated.getVersionId());
                Assertions.assertEquals(updatedDependency.getDependsOnVersionId(), updated.getDependsOnVersionId());
                Assertions.assertEquals(updatedDependency.getCreatedAt(), updated.getCreatedAt());
            } finally {
                dependencyService.delete(dependencyId);
                versionService.delete(dependencyVersionId);
                versionService.delete(versionId);
                packageService.delete(packageId);
                repositoryService.delete(repositoryId);
                usersService.delete(userId);
            }

            Assertions.assertNull(dependencyService.findById(dependencyId));
        }
    }
}
