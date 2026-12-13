package uat;

import models.Dependency;
import models.Installation;
import models.Package;
import models.Repository;
import models.Version;
import services.*;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;

public class At40ForeignKeyMain {

    private static final long MISSING = 99999;

    public static void main(String[] args) throws Exception {
        try (Connection connection = database.Connection.connect()) {
            System.out.println("Connected to: " + connection.getMetaData().getURL());

            RepositoryService repositories = new RepositoryService(connection);
            PackageService packages = new PackageService(connection);
            VersionService versions = new VersionService(connection);
            DependencyService dependencies = new DependencyService(connection);
            InstallationService installations = new InstallationService(connection);
            UsersService users = new UsersService(connection);

            rejected("repository with missing owner",
                () -> repositories.create(new Repository(97001, MISSING, "uat-orphan-repo")));
            rejected("package with missing repository",
                () -> packages.create(new Package(97002, MISSING, "uat-orphan-pkg", "test")));
            rejected("version with missing package",
                () -> versions.create(new Version(97003, MISSING, 1.0, Date.valueOf("2026-11-10"))));
            rejected("dependency with missing version",
                () -> dependencies.create(new Dependency(97004, MISSING, 93002,
                    new Timestamp(System.currentTimeMillis()))));
            rejected("installation with missing user",
                () -> installations.create(new Installation(97005, MISSING, 93001,
                    new Timestamp(System.currentTimeMillis()))));

            rejected("delete user that owns a repository", () -> users.delete(2));
            rejected("delete repository that holds packages", () -> repositories.delete(91001));
            rejected("delete version referenced by a package", () -> packages.delete(92001));

            check("no orphan repository created", repositories.findById(97001) == null);
            check("no orphan package created", packages.findById(97002) == null);
            check("no orphan version created", versions.findById(97003) == null);
            check("alice still exists", users.findById(2) != null);
            check("repository 91001 still exists", repositories.findById(91001) != null);
            check("package 92001 still exists", packages.findById(92001) != null);

            System.out.println("AT-40 finished.");
        }
    }

    private interface Action { void run() throws SQLException; }

    private static void rejected(String label, Action action) {
        try {
            action.run();
            System.out.println("FAIL  " + label + " -> accepted, no error");
        } catch (SQLException e) {
            System.out.println("PASS  " + label + " -> rejected");
        }
    }

    private static void check(String label, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + label);
    }
}
