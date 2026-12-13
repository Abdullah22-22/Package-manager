import java.util.Date;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import models.Installation;
import models.Package;
import models.Repository;
import models.Users;
import models.Version;
import services.InstallationService;
import services.PackageService;
import services.RepositoryService;
import services.UsersService;
import services.VersionService;

class InstallationTest {
    @Test
    void testInstallationCrud() throws Exception {
        try (java.sql.Connection connection = ConnectionTest.connect()) {
            UsersService usersService = new UsersService(connection);
            RepositoryService repositoryService = new RepositoryService(connection);
            PackageService packageService = new PackageService(connection);
            VersionService versionService = new VersionService(connection);
            InstallationService installationService = new InstallationService(connection);
            long userId = 910004L;
            long repositoryId = 910004L;
            long packageId = 910004L;
            long versionId = 910004L;
            long installationId = 910004L;
            Date installedAt = new Date(1711929600000L);
            Date updatedInstalledAt = new Date(1714608000000L);

            Users user = new Users(userId, "Installation Test User", "installation.test@example.com");
            Repository repository = new Repository(repositoryId, userId, "installation-test-repository");
            Package packageModel = new Package(packageId, repositoryId, "installation-test", "Installation test package");
            Version version = new Version(versionId, packageId, 1.0, new java.sql.Date(1711929600000L));
            Installation installation = new Installation(installationId, userId, versionId, installedAt);
            Installation updatedInstallation = new Installation(installationId, userId, versionId, updatedInstalledAt);

            try {
                usersService.create(user);
                repositoryService.create(repository);
                packageService.create(packageModel);
                versionService.create(version);
                installationService.create(installation);

                Installation created = installationService.findById(installationId);
                Assertions.assertNotNull(created);
                Assertions.assertEquals(installation.getUserId(), created.getUserId());
                Assertions.assertEquals(installation.getVersionId(), created.getVersionId());
                Assertions.assertEquals(installation.getInstalledAt(), created.getInstalledAt());

                installationService.update(updatedInstallation);
                Installation updated = installationService.findById(installationId);
                Assertions.assertNotNull(updated);
                Assertions.assertEquals(updatedInstallation.getInstalledAt(), updated.getInstalledAt());
            } finally {
                installationService.delete(installationId);
                versionService.delete(versionId);
                packageService.delete(packageId);
                repositoryService.delete(repositoryId);
                usersService.delete(userId);
            }

            Assertions.assertNull(installationService.findById(installationId));
        }
    }
}
