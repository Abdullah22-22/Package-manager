package uat;

import models.Version;
import services.VersionService;

import java.sql.Connection;
import java.sql.Date;

public class At37VersionMain {

    private static final long V1 = 93001;
    private static final long V2 = 93002;
    private static final long PKG_A = 92001;
    private static final long PKG_B = 92002;

    public static void main(String[] args) throws Exception {
        try (Connection connection = database.Connection.connect()) {
            System.out.println("Connected to: " + connection.getMetaData().getURL());
            VersionService versions = new VersionService(connection);

            // start from a clean fixture
            if (versions.findById(V1) != null) versions.delete(V1);
            if (versions.findById(V2) != null) versions.delete(V2);

            Date released = Date.valueOf("2026-11-10");
            versions.create(new Version(V1, PKG_A, 1.0, released));
            versions.create(new Version(V2, PKG_B, 2.0, released));

            Version v1 = versions.findById(V1);
            check("create+read version 93001", v1 != null
                && v1.getPackageId() == PKG_A
                && v1.getVersionNumber() == 1.0
                && released.toString().equals(v1.getReleaseDate().toString()));

            Version v2 = versions.findById(V2);
            check("create+read version 93002", v2 != null
                && v2.getPackageId() == PKG_B
                && v2.getVersionNumber() == 2.0);

            check("list contains both", versions.findAll().stream()
                .filter(v -> v.getId() == V1 || v.getId() == V2).count() == 2);

            Date newDate = Date.valueOf("2026-12-01");
            versions.update(new Version(V1, PKG_A, 1.1, newDate));
            Version updated = versions.findById(V1);
            check("update version number to 1.1", updated.getVersionNumber() == 1.1);
            check("update release date", newDate.toString().equals(updated.getReleaseDate().toString()));
            check("93002 untouched by the update", versions.findById(V2).getVersionNumber() == 2.0);

            versions.delete(V1);
            check("93001 deleted", versions.findById(V1) == null);
            check("93002 still present after deleting 93001", versions.findById(V2) != null);

            // restore 93001 so later cases (AT-38, AT-39) have their fixture
            versions.create(new Version(V1, PKG_A, 1.0, released));
            check("93001 restored for later cases", versions.findById(V1) != null);

            System.out.println("AT-37 finished.");
        }
    }

    private static void check(String label, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + label);
    }
}
