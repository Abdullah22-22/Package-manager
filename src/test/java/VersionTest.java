import java.time.LocalDate;
import java.util.Date;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import models.Package;
import models.Repository;
import models.Users;
import models.Version;
import services.PackageService;
import services.RepositoryService;
import services.UsersService;
import services.VersionService;

class VersionTest {
    @Test
    void testVersionCrud() throws Exception {
        try (java.sql.Connection connection = ConnectionTest.connect()) {
            UsersService usersService = new UsersService(connection);
            RepositoryService repositoryService = new RepositoryService(connection);
            PackageService packageService = new PackageService(connection);
            VersionService versionService = new VersionService(connection);
            long userId = 910003L;
            long repositoryId = 910003L;
            long packageId = 910003L;
            long versionId = 910003L;
            Date releaseDate = new java.sql.Date(1711929600000L);
            Date updatedReleaseDate = new java.sql.Date(1714608000000L);

            Users user = new Users(userId, "Version Test User", "version.test@example.com");
            Repository repository = new Repository(repositoryId, userId, "version-test-repository");
            Package packageModel = new Package(packageId, repositoryId, "version-test", "Version test package");
            Version version = new Version(versionId, packageId, 1.0, releaseDate);
            Version updatedVersion = new Version(versionId, packageId, 2.0, updatedReleaseDate);

            try {
                usersService.create(user);
                repositoryService.create(repository);
                packageService.create(packageModel);
                versionService.create(version);

                Version created = versionService.findById(versionId);
                Assertions.assertNotNull(created);
                Assertions.assertEquals(version.getVersionNumber(), created.getVersionNumber());
                Assertions.assertEquals(toLocalDate(version.getReleaseDate()), toLocalDate(created.getReleaseDate()));

                versionService.update(updatedVersion);
                Version updated = versionService.findById(versionId);
                Assertions.assertNotNull(updated);
                Assertions.assertEquals(updatedVersion.getVersionNumber(), updated.getVersionNumber());
                Assertions.assertEquals(toLocalDate(updatedVersion.getReleaseDate()), toLocalDate(updated.getReleaseDate()));
            } finally {
                versionService.delete(versionId);
                packageService.delete(packageId);
                repositoryService.delete(repositoryId);
                usersService.delete(userId);
            }

            Assertions.assertNull(versionService.findById(versionId));
        }
    }

    private static LocalDate toLocalDate(Date date) {
        return new java.sql.Date(date.getTime()).toLocalDate();
    }
}
