package support;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;

import models.Dependency;
import models.Installation;
import models.Package;
import models.Repository;
import models.Users;
import models.Version;
import services.DependencyService;
import services.InstallationService;
import services.PackageService;
import services.RepositoryService;
import services.UsersService;
import services.VersionService;

public final class TestData implements AutoCloseable {
    public static final Date APRIL_2024 = new Date(1711929600000L);
    public static final Date MAY_2024 = new Date(1714608000000L);

    public interface Deletion {
        void run() throws SQLException;
    }

    private final Connection connection;
    private final Deque<Deletion> deletions = new ArrayDeque<>();

    public final UsersService users;
    public final RepositoryService repositories;
    public final PackageService packages;
    public final VersionService versions;
    public final InstallationService installations;
    public final DependencyService dependencies;

    public TestData(Connection connection) {
        this.connection = connection;
        this.users = new UsersService(connection);
        this.repositories = new RepositoryService(connection);
        this.packages = new PackageService(connection);
        this.versions = new VersionService(connection);
        this.installations = new InstallationService(connection);
        this.dependencies = new DependencyService(connection);
    }

    public Connection connection() {
        return connection;
    }

    public Users user(long id) throws SQLException {
        Users user = new Users(id, "user-" + id, "user-" + id + "@example.com");
        users.create(user);
        deletions.push(() -> users.delete(id));
        return user;
    }

    public Repository repository(long id, long ownerId) throws SQLException {
        Repository repository = new Repository(id, ownerId, "repository-" + id);
        repositories.create(repository);
        deletions.push(() -> repositories.delete(id));
        return repository;
    }

    public Package pkg(long id, long repositoryId) throws SQLException {
        Package pkg = new Package(id, repositoryId, "package-" + id, "Description of package " + id);
        packages.create(pkg);
        deletions.push(() -> packages.delete(id));
        return pkg;
    }

    public Version version(long id, long packageId, double number) throws SQLException {
        Version version = new Version(id, packageId, number, java.sql.Date.valueOf("2024-04-01"));
        versions.create(version);
        deletions.push(() -> versions.delete(id));
        return version;
    }

    public Installation installation(long id, long userId, long versionId) throws SQLException {
        Installation installation = new Installation(id, userId, versionId, APRIL_2024);
        installations.create(installation);
        deletions.push(() -> installations.delete(id));
        return installation;
    }

    public Dependency dependency(long id, long versionId, long dependsOnVersionId) throws SQLException {
        Dependency dependency = new Dependency(id, versionId, dependsOnVersionId, APRIL_2024);
        dependencies.create(dependency);
        deletions.push(() -> dependencies.delete(id));
        return dependency;
    }

    public Version versionChain(long id) throws SQLException {
        user(id);
        repository(id, id);
        pkg(id, id);
        return version(id, id, 1.0);
    }

    public void cleanup(Deletion deletion) {
        deletions.push(deletion);
    }

    @Override
    public void close() throws SQLException {
        SQLException failure = null;
        while (!deletions.isEmpty()) {
            try {
                deletions.pop().run();
            } catch (SQLException exception) {
                if (failure == null) failure = exception; else failure.addSuppressed(exception);
            }
        }
        if (failure != null) throw failure;
    }
}
