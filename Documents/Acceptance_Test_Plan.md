# Pakettimies Acceptance Test Plan

**Status:** Draft for execution; no acceptance tests have been executed as part of writing this plan.  
**Baseline:** Repository implementation reviewed on 16 November 2026.
**Acceptance owner:** Product Owner / course lecturer, supported by the project team.

## 1. Purpose and scope

Determine whether Pakettimies supports its intended account, repository, package, and tracking workflows with persistent data, appropriate access restrictions, useful feedback, and usable translations.

The primary acceptance interface is the JavaFX application, `PackageManagerApp`. The legacy CLI is `Main`. Backend-only functionality is evaluated through a developer-operated service harness against the acceptance database, with results reviewed by the acceptance owner. Those checks demonstrate backend capability; they do not establish that a user can perform the same operation in the GUI.

| Requirement | Acceptance coverage |
|---|---|
| Start, navigate, report database availability, and exit | AT-01–03, AT-32–33 |
| Register, authenticate, log out, and use guest mode | AT-04–10, AT-35 |
| Create repositories and manage packages with ownership restrictions | AT-11–19 |
| Query users and preserve data | AT-20, AT-31 |
| Create and delete local files | AT-21–24 |
| English, Finnish, Arabic, and Japanese support | AT-25–30, AT-43 |
| User/repository/package CRUD and version/dependency/installation tracking | AT-36–41 |
| Legacy CLI and container execution | AT-34–35, AT-42 |

Out of scope: downloading or executing real software packages, automatic dependency resolution, semantic version ranges, remote repository synchronization, and performance/load certification. Installation currently means a database tracking record. The Update tool currently displays a message; it does not implement package updates.

## 2. Entry criteria and environment

Before execution:

1. Select a candidate commit and record OS, architecture, JDK, Maven, MariaDB, and JavaFX versions. Use a Java runtime compatible with the pinned JavaFX dependency; the Dockerfile uses JDK 21, while the compiler target in `pom.xml` is Java 17.
2. Provision a dedicated, disposable MariaDB database named `otp1_pacman` on a test instance. Configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` through the application's environment or an untracked `.env`. The account must be able to create tables and perform CRUD. Do not use a shared development or production database.
3. Launch the GUI with `mvn javafx:run`. Its startup runs schema setup and seeds an empty database. Confirm the schema is current; `CREATE TABLE IF NOT EXISTS` does not migrate old tables. The seeded `pakettimies` user has an empty password hash and is not a usable test login: register the accounts below.
4. Provide a desktop display or X server, plus fonts that render Arabic and Japanese. For automated GUI regression on Linux, use Xvfb if available.
5. Create an isolated writable temporary directory for file tests, and a separate directory that the test process cannot write to. Never target project or personal files.
6. Run existing regression checks with `mvn test` and `mvn verify`; retain Surefire results and the JaCoCo report. If GUI tests are skipped because no display is present, record that limitation. Where available, run `xvfb-run -a mvn verify` to include GUI tests.
7. Prepare a small developer-operated harness for AT-36–41 using the existing models and services with a real MariaDB connection. Record its source and invocation with the evidence. If unavailable, mark those cases Blocked rather than claiming GUI coverage.

Automated tests use H2 in MariaDB compatibility mode, so successful unit tests do not replace real MariaDB acceptance checks. `pom.xml` sets minimum line coverage to 80% and branch coverage to 60%; Jenkins currently passes `-Djacoco.haltOnFailure=false`. A green Jenkins run alone therefore does not prove the coverage gate passed.

## 3. Test data and execution rules

| Fixture | Values / preparation |
|---|---|
| Account A | Register `uat_alice`, `uat.alice@example.com`, password `Uat-Alice-2026!`; record generated user ID as A. |
| Account B | Register `uat_bob`, `uat.bob@example.com`, password `Uat-Bob-2026!`; record generated user ID as B. |
| Repository A | ID `91001`, name `uat-repo-alice`, created while signed in as A. |
| Repository B | ID `91002`, name `uat-repo-bob`, created while signed in as B. |
| Package A | ID `92001`, repository `91001`, name `uat-app`, description `Acceptance test application`. |
| Package B | ID `92002`, repository `91002`, name `uat-library`, description `Acceptance test library`. |
| Disposable package | ID `92003`, repository `91001`, name `uat-remove`, description `Safe deletion fixture`; no versions. |
| Versions | IDs `93001` (Package A, number `1.0`) and `93002` (Package B, number `2.0`), release date `2026-11-10`. Seed through services for backend and deletion tests. |
| Dependency | ID `94001`: version `93001` depends on `93002`. |
| Installation | ID `95001`: user A installed version `93001`; record the supplied installation timestamp. |
| File | `uat-note.txt` inside the isolated temporary directory. |
| Unicode samples | `Ääkköset`, `حزمة تجريبية`, `テストパッケージ`; use unique package names/IDs when creating records. |

Use a fresh database or restore the baseline before a full run. Confirm fixture IDs and names are unused. Perform AT-04 for both accounts, then AT-11 and AT-12 for both owners before cross-owner checks. Create versions and relationships only after package creation; perform destructive cases on copies or restore fixtures afterward. Execute each invalid-input variant separately.

For each write, verify the affected row and relevant row counts using read-only SQL or service queries. The GUI's Query tool lists users, not packages or repositories. For rejected writes, compare before/after data and confirm no partial record was created. Use unique additional IDs for variations and record them.

**Priority:** P0 = essential workflow, access control, or data integrity; P1 = required supporting behavior; P2 = supplementary workflow. A priority indicates execution order and impact, not a preassigned result.

## 4. GUI acceptance scenarios

The expected results below are acceptance criteria. A difference in current behavior is a failure or an explicitly recorded product decision, never an automatic pass.

### Startup and accounts

| ID | Priority | Preconditions and steps | Expected result |
|---|---|---|---|
| AT-01 | P0 | Start with an empty configured MariaDB database. Select English. Open Status after continuing as guest. Restart once. | Schema and default seed are created; account and home screens open; database reports online. Restart does not duplicate seed rows or erase data. |
| AT-02 | P1 | Open Status, Tools, Settings, and each available form; use Back. Cancel the startup language dialog on a separate launch. | Navigation reaches the expected screen without errors or accidental writes. Startup cancellation uses English. |
| AT-03 | P1 | Use Quit from the home screen; relaunch and close the window normally. | Window closes cleanly; relaunch succeeds and saved database records remain. |
| AT-04 | P0 | Register Account A, then log out and register Account B with the fixture credentials. Inspect Settings after each registration. | One account is created per registration; user is signed in automatically; Settings shows the correct username. Password entry is masked. |
| AT-05 | P0 | Log out and log in with each account's exact credentials. | Correct account is authenticated and its repository write permissions apply. |
| AT-06 | P0 | From logged-out state, try an unknown username, incorrect password, and blank login fields separately. Then try valid credentials. | Invalid attempts do not authenticate or enable writes; useful failure feedback appears. A later valid login works. |
| AT-07 | P1 | Register with each required field empty and whitespace-only; repeat with a duplicate username and a duplicate email. | Registration is rejected with useful feedback and no new user. Duplicate submissions do not overwrite the existing account. |
| AT-08 | P1 | Attempt registration with `not-an-email`, `user@`, and `user name@example.com`, using otherwise unique fields. | Invalid email is rejected and no account is created. This criterion is a known implementation gap; see section 7. |
| AT-09 | P0 | Continue as guest. Inspect Settings and Tools. Attempt protected operations through `PackageController` as a guest using the harness. | Guest identity is shown. Add Package, Remove Package, and Add Repository are disabled; controller calls reject writes and leave data unchanged. Local file tools follow the separate policy in section 7. |
| AT-10 | P0 | Log in as A, log out through Settings, enter guest mode, then log in as B. | A's session ends; guest cannot perform protected writes; B gets B's identity and permissions without retaining A's ownership. |

### Repositories and packages

| ID | Priority | Preconditions and steps | Expected result |
|---|---|---|---|
| AT-11 | P0 | As A, use Tools → Add Repository with Repository A's ID/name. Repeat as B for Repository B. | Success feedback appears; each repository is stored once with the signed-in user as owner. |
| AT-12 | P0 | As each owner, add the corresponding package using its fixture values. | Package is stored once with the submitted ID, repository, name, and description; success feedback appears. |
| AT-13 | P1 | Submit repository/package forms with blank or whitespace-only names; omit package description. Try blank, alphabetic, fractional, and overflowing numeric IDs separately. | Invalid submissions are rejected with useful feedback; no new rows appear; application remains usable. |
| AT-14 | P1 | Create an additional repository/package with leading and trailing spaces in the name and description. Retry a used repository ID/name and package ID/name using otherwise valid values. | Text is trimmed on creation. Duplicate IDs or globally unique names are rejected without modifying existing rows. |
| AT-15 | P0 | As A, add a package to Repository B; separately submit an unused repository ID. | Both attempts are rejected; no package is stored and repository ownership is unchanged. |
| AT-16 | P0 | As A, create the disposable package, then remove it by ID. | Deletion succeeds; that package is absent in the database and unrelated packages remain. |
| AT-17 | P0 | As B, attempt to remove Package A. Then try an unused package ID and a nonnumeric ID. | Cross-owner removal is denied; other invalid inputs report failure; Package A and its relationships remain. |
| AT-18 | P0 | Seed a version belonging to Package A. As A, try to remove Package A; repeat with dependency/installation fixtures present. | Foreign-key restrictions prevent deletion while versions reference the package; no child or parent rows are lost. No cascade is assumed. UI reports failure and remains usable. |
| AT-19 | P1 | As A, save separate packages containing each Unicode sample and a name such as `uat O'Reilly`. Try SQL-like text in a package description. | Valid text round-trips without corruption; input is treated as data; unrelated tables and rows remain intact. |

### Query and local files

| ID | Priority | Preconditions and steps | Expected result |
|---|---|---|---|
| AT-20 | P1 | As a signed-in user and then a guest, select Tools → Query. For the empty result variant, use a separate schema with no user rows and do not restart GUI setup before querying. | Existing users display ID, username, and email without password hashes. Empty query gives the no-users message. Guest visibility requires the policy decision in section 7. |
| AT-21 | P1 | Tools → Add: enter the fixture filename and temporary directory. Repeat once. Before repeating, place known content in the file. | First request creates an empty file in the selected directory. Second reports that it exists and preserves its content. |
| AT-22 | P1 | Tools → Remove: delete the fixture file, then repeat. | First request deletes the file and confirms success; second reports no deletion without crashing. Other files remain. |
| AT-23 | P1 | In each file form, leave filename/directory blank; try a nonexistent parent directory and a directory the process cannot write to. Use a fixture file in the protected directory for deletion. | Blank input is rejected. Failed filesystem operations report failure, create/delete nothing unexpectedly, and permit navigation back. Skip the permission variant only with a recorded environment limitation, not a pass. |
| AT-24 | P1 | As guest, repeat create/delete using a Unicode filename and a directory containing spaces. | Exact requested file path is handled correctly. Guest file access matches the policy decision in section 7; no package/repository database record changes. |

### Localization and persistence

| ID | Priority | Preconditions and steps | Expected result |
|---|---|---|---|
| AT-25 | P1 | Launch separately in English, Finnish, Arabic, and Japanese. Inspect account, home, Status, Tools, Settings, and available forms, including validation messages. | Supported text is translated consistently; no raw keys or `!key!` placeholders appear. Record untranslated strings as defects. |
| AT-26 | P1 | In each language, inspect the default window size; enter Unicode text, trigger errors, and navigate with keyboard and mouse. Include Arabic mixed with numeric IDs and Latin filenames. | Glyphs render; reading order is understandable; essential text and controls are accessible without clipping that prevents completing a workflow. A fluent reviewer assesses Arabic/Japanese readability; full RTL layout requires the decision in section 7. |
| AT-27 | P1 | Change language through Settings; navigate through forms and home, then cancel another language-change dialog. | New language appears on rebuilt screens and the window title; cancellation retains the current language. |
| AT-28 | P1 | As A, select Japanese; log out, restart, choose English at startup, then log in as A. Give B a different saved language and log in as B. | A's saved Japanese preference is restored on login; B's preference remains separate. Inspect the title as well as screen text for consistency. |
| AT-29 | P1 | Switch language as guest, restart, then log in as A. Register a new account while Finnish is selected and inspect its saved locale. | Guest selection does not overwrite A's preference. Registration stores the active language for the new account. Guest preferences need not survive restart. |
| AT-30 | P2 | In an isolated `Messages` harness, request a nonexistent key and an unsupported locale with JVM default language set to English. | Missing key returns `!key!` without throwing; unsupported locale falls back to English. This intentional harness placeholder is distinct from a visible missing translation in AT-25. |
| AT-43 | P0 | As A, create a package with English text. Switch to Arabic and open Tools → Browse packages. Then use Translate package to save an Arabic name and description, reopen the browse screen, and switch to Finnish. | Before the translation is saved, the package shows its original English text even though the interface is Arabic. After saving, the browse screen shows the Arabic name. In Finnish the same package returns to its original text, because no Finnish translation exists. Verify the matching rows in `package_translation`. |
| AT-31 | P0 | Create repositories/packages and save language preferences; close and restart the GUI against the same MariaDB database. Query stored data and repeat an owner operation. | IDs, relationships, text, and locale preferences persist; ownership restrictions still hold. |

### Failure handling and supplementary interfaces

| ID | Priority | Preconditions and steps | Expected result |
|---|---|---|---|
| AT-32 | P0 | Launch against an unreachable test database or invalid credentials. Enter guest mode, inspect Status, and attempt Query/login. Restore configuration and relaunch. | Application stays usable; Status reports database not ready; database operations report failure without false success. Relaunch with valid configuration restores operation. |
| AT-33 | P0 | Start online and log in as A, stop only the dedicated database instance, then attempt a package write and Query. Restore the database and retry. | Failed requests report failure with no partial rows. A subsequent successful retry stores exactly one record. Check actual rows if a connection fails around commit. Status currently caches startup readiness; see section 7. |
| AT-34 | P2 | On a development machine with Bash/Maven, select Settings → Run Tests and inspect its terminal output. Use Tools → Update separately. | Run Tests starts Maven and displays its progress message; determine final test outcome from Maven output, not this message. Update displays its placeholder message without claiming a real package upgrade. |
| AT-35 | P0 | Launch legacy `Main` from an IDE/run configuration with project runtime dependencies, separately from the GUI. Exercise navigation, invalid commands, Query, file tools, language changes, quit, and input EOF. Attempt Add Package without authentication. | Navigation and EOF exit cleanly; tools handle errors without corrupting data. If CLI is included in the authenticated product, package writes must enforce the same access policy as the GUI. Current CLI bypasses authentication; record a failure or an explicitly approved exclusion, per section 7. |

## 5. Backend acceptance scenarios

Run these against MariaDB through the prepared harness, not through SQL inserts that bypass the services under test. SQL may be used to verify outcomes. Save method calls, inputs, outputs/exceptions, and before/after database evidence. Use a disposable fixture graph for each case.

| ID | Priority | Preconditions and steps | Expected result |
|---|---|---|---|
| AT-36 | P1 | Through `UsersService`, `RepositoryService`, and `PackageService`, create disposable linked records; read by ID and list; update email, repository name, and package description; delete children before parents. | Reads match submitted values; updates affect only intended records; deleted records are absent. This covers backend CRUD only; account editing and general CRUD are not GUI workflows. |
| AT-37 | P1 | Through `VersionService`, create versions `93001` and `93002`; read/list; change `93001` to number `1.1` and a new release date; delete it after dependent records are removed. | Package associations, numeric versions, and calendar dates persist; update and deletion are reflected in subsequent reads. Do not infer semantic version support from the DOUBLE column. |
| AT-38 | P1 | Through `DependencyService`, create dependency `94001`; read/list; update it to point to another existing fixture version; delete it. | Stored endpoints and timestamp match supplied values; update affects only this relationship; deletion leaves versions intact. This does not test automatic dependency installation. |
| AT-39 | P1 | Through `InstallationService`, create installation `95001`; read/list; update to another valid user/version; delete it. | User, version, and timestamp match supplied values within database precision; update persists; deletion removes only the installation record. No actual software is installed. |
| AT-40 | P0 | Through services, attempt a repository with missing owner, package with missing repository, version with missing package, dependency with either endpoint missing, and installation with missing user/version. Try deleting a referenced user, repository, and version. | Foreign-key failures preserve existing rows and prevent orphans. After removing referencing records in order, valid deletion succeeds. |
| AT-41 | P0 | Register two additional accounts with the same password using `AuthService`; inspect stored hashes without publishing them, and authenticate both. | Password is never stored as plaintext; salted hashes differ for the same password; both correct passwords authenticate and wrong passwords fail. Evidence records comparisons only, not credentials/hashes. |

## 6. Container acceptance

**AT-42 (P1):** Build the candidate Dockerfile locally and launch with a working X server and a database URL reachable from inside the container. Supply test credentials at runtime. Confirm startup, fonts, registration/login, repository/package creation, a file operation in a mounted disposable directory, quit, and persistence after restarting against the same database. Repeat on each architecture claimed for the release (`linux/amd64` and `linux/arm64` in Jenkins), recording unavailable architecture checks as Blocked. Do not publish an image as part of this test.

Expected result: the container presents a usable GUI, reaches MariaDB, handles all four language scripts, and stores data correctly. File persistence is required only for the mounted directory. A run with `--network none` can cover offline error handling but cannot establish connectivity to an external MariaDB instance.

## 7. Known gaps and decisions before sign-off

These observations come from source review, not executed acceptance results. The acceptance owner must resolve policy questions and decide whether each implementation gap blocks the candidate release.

| Observation | Affected cases / decision |
|---|---|
| Registration checks nonblank email but does not call the existing email validator. | AT-08 is expected to expose a gap against the README's malformed-email rejection claim. Do not silently weaken the criterion. |
| CLI package creation calls `PackageService` directly without authentication or ownership checks. | AT-35: fix the bypass if CLI is shipped under the shared access policy, or explicitly exclude legacy CLI from the accepted product and its delivery instructions. |
| Guest mode can query all users' names/emails and use local file tools. | AT-20/24: confirm intended visibility and file permissions. Repository/package guest restrictions do not currently cover these tools. |
| The GUI now has a package browsing screen and a package translation form. It still has no repository browsing screen, version editor, dependency editor, or installation workflow. | AT-11–19 can verify package creation through the browse screen. Repository, version, dependency and installation data still need independent verification, and AT-36–40 remain backend-only. |
| Package services read translated content: `PackageService.findAll(Locale)` and `findById(long, Locale)` join `package_translation` and fall back to the original text with `COALESCE`. The browse screen and the translation form use them. | AT-25 covers interface translation only. Add a case that saves a translation, switches language, and confirms the browse screen shows the translated name, while a package with no translation for that language still shows its original text. |
| Arabic resources exist without explicit GUI right-to-left orientation configuration. | AT-26: record actual readability; agree whether full RTL layout is a release requirement. |
| Login restores locale, but does not explicitly refresh the stage title. | AT-28 must inspect both title and content; record any mismatch. |
| GUI Status uses database readiness captured at startup; CLI Status always shows database not ready. | AT-33/35: do not interpret Status as a live health check. Confirm whether live/accurate status is required for release. |
| Services do not consistently enforce the standalone input validator; IDs have no explicit positive-only UI rule. Dependency cycle/self-reference policy is unspecified. | Before adding boundary acceptance criteria, agree on ID, version, and dependency rules. Do not claim negative-version or cycle rejection based only on validator existence. |

## 8. Execution, defects, and exit criteria

Run startup/account and ownership cases first, then package/file/localization workflows, backend integrity, failure handling, CLI, and container checks. Repeat P0 cases after a relevant fix and rerun affected language variants after UI/resource changes.

Use this record for each case and each variant:

| Run ID / commit | Case / variant | Tester / date | Environment / locale | Actual result | Status | Evidence / defect |
|---|---|---|---|---|---|---|
| To fill | AT-xx | To fill | To fill | Not executed | Not run | To fill |

Allowed statuses: **Not run, Pass, Fail, Blocked**. A blocked or skipped test is not a pass. Attach screenshots for UI/translation results, sanitized logs for errors, and before/after row evidence for persistence and access checks. Report expected versus actual behavior, exact reproduction steps, affected commit, and severity. Use Critical for unauthorized writes/data loss, Major for a blocked core workflow, and Minor for cosmetic issues that do not prevent use.

Acceptance is complete when:

- All in-scope P0 and P1 cases and language variants pass, or each exception has explicit acceptance-owner approval with impact and follow-up recorded.
- No unresolved Critical or Major defects remain without an explicit release exception; authorization and data-integrity failures receive particular review.
- Required GUI, real MariaDB, and claimed container architecture runs have evidence; unavailable environments remain visible as limitations.
- Regression results, skips, and actual coverage-gate outcome are recorded. Backend tests and placeholder actions are not reported as completed end-user workflows.
- All scope/policy decisions in section 7 that affect release criteria are resolved and recorded.
- The tester recommends an outcome and the acceptance owner signs off on the tested commit.

**Sign-off record:** candidate commit; execution dates; tester; passed/failed/blocked/not-run totals; defect links; approved exceptions; coverage report; acceptance-owner name/date; decision (Accepted / Accepted with exceptions / Rejected).

After evidence collection, remove the disposable database and temporary files, or restore the clean baseline. If retaining the schema, delete dependent records before their referenced parents; do not delete the seeded owner ahead of its repository.

## 9. Project references

- [Project overview and setup](../README.md)
- [Localization documentation](Localization_Documentation.md)
- [GUI workflows](../src/main/java/PackageManagerApp.java)
- [Authentication controller](../src/main/java/controllers/AuthController.java) and [package controller](../src/main/java/controllers/PackageController.java)
- [Database schema and seed](../src/main/java/database/SetupHandler.java)
- [Build and coverage configuration](../pom.xml), [Jenkins pipeline](../Jenkinsfile), and [Dockerfile](../Dockerfile)
- [Existing automated tests](../src/test/java/)
