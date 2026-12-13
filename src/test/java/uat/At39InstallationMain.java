package uat;

import models.Installation;
import services.InstallationService;
import services.UsersService;
import services.VersionService;

import java.sql.Connection;
import java.sql.Timestamp;

public class At39InstallationMain {

    private static final long INST = 95001;
    private static final long USER_A = 2;   // uat_alice
    private static final long USER_B = 3;   // uat_bob
    private static final long V1 = 93001;
    private static final long V2 = 93002;

    public static void main(String[] args) throws Exception {
        try (Connection connection = database.Connection.connect()) {
            System.out.println("Connected to: " + connection.getMetaData().getURL());
            InstallationService installations = new InstallationService(connection);
            UsersService users = new UsersService(connection);
            VersionService versions = new VersionService(connection);

            if (installations.findById(INST) != null) installations.delete(INST);

            Timestamp installedAt = Timestamp.valueOf("2026-11-20 10:00:00");
            installations.create(new Installation(INST, USER_A, V1, installedAt));

            Installation read = installations.findById(INST);
            check("create+read installation", read != null
                && read.getUserId() == USER_A
                && read.getVersionId() == V1);
            check("installed_at matches supplied value",
                read.getInstalledAt() != null
                    && Math.abs(read.getInstalledAt().getTime() - installedAt.getTime()) < 1000);
            check("list contains installation", installations.findAll().stream()
                .anyMatch(i -> i.getId() == INST));

            installations.update(new Installation(INST, USER_B, V2, installedAt));
            Installation updated = installations.findById(INST);
            check("update user to bob", updated.getUserId() == USER_B);
            check("update version to 93002", updated.getVersionId() == V2);

            installations.delete(INST);
            check("installation deleted", installations.findById(INST) == null);
            check("user bob still present", users.findById(USER_B) != null);
            check("version 93002 still present", versions.findById(V2) != null);

            System.out.println("AT-39 finished. No software was actually installed.");
        }
    }

    private static void check(String label, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + label);
    }
}
