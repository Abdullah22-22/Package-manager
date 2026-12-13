package uat;

import models.Package;
import models.Repository;
import models.Users;
import services.PackageService;
import services.RepositoryService;
import services.UsersService;

import java.sql.Connection;

public class At36BackendCrudMain {

    private static final long USER_ID = 96001;
    private static final long REPO_ID = 96002;
    private static final long PKG_ID  = 96003;

    public static void main(String[] args) throws Exception {
        try (Connection connection = database.Connection.connect()) {
            System.out.println("Connected to: " + connection.getMetaData().getURL());

            UsersService users = new UsersService(connection);
            RepositoryService repositories = new RepositoryService(connection);
            PackageService packages = new PackageService(connection);

            users.create(new Users(USER_ID, "uat_crud", "uat.crud@example.com"));
            repositories.create(new Repository(REPO_ID, USER_ID, "uat-crud-repo"));
            packages.create(new Package(PKG_ID, REPO_ID, "uat-crud-pkg", "original description"));

            check("create+read user", "uat_crud".equals(users.findById(USER_ID).getUsername()));
            check("create+read repository", "uat-crud-repo".equals(repositories.findById(REPO_ID).getName()));
            check("create+read package", "original description".equals(packages.findById(PKG_ID).getDescription()));

            check("list users", users.findAll().stream().anyMatch(u -> u.getId() == USER_ID));
            check("list repositories", repositories.findAll().stream().anyMatch(r -> r.getId() == REPO_ID));
            check("list packages", packages.findAll().stream().anyMatch(p -> p.getId() == PKG_ID));

            users.update(new Users(USER_ID, "uat_crud", "changed@example.com"));
            repositories.update(new Repository(REPO_ID, USER_ID, "uat-crud-repo-renamed"));
            packages.update(new Package(PKG_ID, REPO_ID, "uat-crud-pkg", "changed description"));

            check("update email", "changed@example.com".equals(users.findById(USER_ID).getEmail()));
            check("update repository name", "uat-crud-repo-renamed".equals(repositories.findById(REPO_ID).getName()));
            check("update package description", "changed description".equals(packages.findById(PKG_ID).getDescription()));

            check("unrelated package 92001 untouched", packages.findById(92001) != null);

            packages.delete(PKG_ID);
            repositories.delete(REPO_ID);
            users.delete(USER_ID);

            check("package deleted", packages.findById(PKG_ID) == null);
            check("repository deleted", repositories.findById(REPO_ID) == null);
            check("user deleted", users.findById(USER_ID) == null);

            System.out.println("AT-36 finished.");
        }
    }

    private static void check(String label, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + label);
    }
}
