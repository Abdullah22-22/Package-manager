package uat;

import models.Dependency;
import models.Version;
import services.DependencyService;
import services.VersionService;

import java.sql.Connection;
import java.sql.Date;
import java.sql.Timestamp;

public class At38DependencyMain {

    private static final long DEP = 94001;
    private static final long V1 = 93001;
    private static final long V2 = 93002;
    private static final long V3 = 93003;
    private static final long PKG_B = 92002;

    public static void main(String[] args) throws Exception {
        try (Connection connection = database.Connection.connect()) {
            System.out.println("Connected to: " + connection.getMetaData().getURL());
            DependencyService dependencies = new DependencyService(connection);
            VersionService versions = new VersionService(connection);

            if (dependencies.findById(DEP) != null) dependencies.delete(DEP);
            if (versions.findById(V3) == null) {
                versions.create(new Version(V3, PKG_B, 3.0, Date.valueOf("2026-11-10")));
            }

            java.util.Date created = new Timestamp(System.currentTimeMillis());
            dependencies.create(new Dependency(DEP, V1, V2, created));

            Dependency read = dependencies.findById(DEP);
            check("create+read dependency", read != null
                && read.getVersionId() == V1
                && read.getDependsOnVersionId() == V2);
            check("created_at stored", read.getCreatedAt() != null);
            check("list contains dependency", dependencies.findAll().stream()
                .anyMatch(d -> d.getId() == DEP));

            dependencies.update(new Dependency(DEP, V1, V3, created));
            Dependency updated = dependencies.findById(DEP);
            check("update points to version 93003", updated.getDependsOnVersionId() == V3);
            check("other endpoint unchanged", updated.getVersionId() == V1);

            dependencies.delete(DEP);
            check("dependency deleted", dependencies.findById(DEP) == null);
            check("version 93001 still intact", versions.findById(V1) != null);
            check("version 93002 still intact", versions.findById(V2) != null);

            versions.delete(V3);
            System.out.println("AT-38 finished.");
        }
    }

    private static void check(String label, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + label);
    }
}
