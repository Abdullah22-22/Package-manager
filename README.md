# Pakettimies

*the fight of gods: pacman vs pakettimies, who will come out victorious*

> **Team project.** Pakettimies was started by a team of four students in sprints 1–4.
> After sprint 4 the team was reorganized and merged with the MallPlanner team: I and
> a teammate joined, and the merged team chose to continue Pakettimies through sprints 5–8.
> My own part is listed under [Authors](#15-authors).
>
> The team's original repository is private, so this is my personal copy. It was moved
> here in a single commit, so the full commit history is not shown. I'm happy to walk you
> through the original history and my part of the work on request.

## 1. Overview

Pakettimies is a package manager you host yourself. You create repositories, put
packages in them, give those packages versions, and record which version depends
on which. A JavaFX desktop application sits on top, and the original terminal
interface still works. Everything is stored in MariaDB.

It was built for people who run Linux and want a package repository inside their
own network instead of a public one. Java 17, JavaFX, Maven, MariaDB, Jenkins,
Docker and SonarQube. Eight sprints, two weeks each, autumn 2026.

## 2. Product vision

**A self-sustaining package manager, comparable to pacman, that a team can host
on their own machine.**

The goals we set at the start:

- store packages, versions, dependencies and installations in a relational database
- let a signed-in user own a repository, and stop anyone else from writing to it
- run the same logic from a desktop interface and from the command line
- support four interface languages, two of them not written in the Latin alphabet
- ship as a Docker image so nobody has to build it to try it

We called the project complete when a user could start the published image,
create a repository, add a package, restart, and still see it — in the language
they picked.

Two things from the original plan were cut: public hosting, and scanning uploads
for malicious code. Both needed more time than the database and the interface
left us.

## 3. Project plan and sprint structure

Scrum, eight sprints of two weeks. Each sprint ended with a review where the
lecturer acted as Product Owner. Trello held the board the whole way through.

| Sprint | Goal |
|---|---|
| 1 | Form the team, pick the topic, write the vision and the project plan |
| 2 | Data model, MariaDB, CRUD, unit tests, coverage reporting |
| 3 | Jenkins pipeline, first Docker image, finish the terminal interface |
| 4 | JavaFX interface on top of the CLI, push the image to Docker Hub |
| 5 | Interface localization: English, Finnish, Arabic, Japanese |
| 6 | Database localization, user accounts, access control, SonarQube review |
| 7 | Quality assurance: acceptance testing, usability evaluation, fixes |
| 8 | Documentation and finalization |

Every sprint has its own folder with the planning and the review report:
[Documents/Sprint_reports/](Documents/Sprint_reports/)

## 4. Sprint 1 – Project planning and vision

We formed the team, picked the topic, and set up the places the work would live:
a GitHub repository and a Trello workspace. We wrote the product vision and the
project plan, and drew a first UI blueprint in Figma.

The project plan named the risk we knew was coming: malicious packages. If the
repository is ever publicly reachable, somebody will upload something bad, and
the worst case is a corrupted database. Our answer was to keep public access out
of scope.

The backlog was created on Trello in this sprint and refined at the end of every
sprint after it.

[Sprint 1 planning](Documents/Sprint_reports/Sprint_1/Sprint1_planning.md) ·
[Sprint 1 review](Documents/Sprint_reports/Sprint_1/Sprint1_report.md)

## 5. Sprint 2 – Requirements and database

We drew the ER diagram first: User, Repository, Package, Version, Installation,
Dependency.

We started on MongoDB and moved to MariaDB during the sprint, because the data is
relational and the course required a relational database. The migration was
mostly mechanical, because the ER diagram already existed. That is the clearest
example in this project of planning saving time later.

Then the JDBC connection, the tables, and CRUD operations tested against them.
Unit tests were written with JUnit 5, and JaCoCo was added to Maven to report
coverage.

- Use case diagram: [Pakettimies_Usecase.drawio.png](diagrams/Pakettimies_Usecase.drawio.png)
- ER diagram: [Pakettimies_ER_diagram.png](diagrams/sprint6/Pakettimies_ER_diagram.png)
- Class diagram: [Pakettimies_UML_diagram.png](diagrams/sprint6/Pakettimies_UML_diagram.png)

Tests run against in-memory H2 in MariaDB compatibility mode, so they need no
database server. That choice is convenient and it has a cost, which Sprint 7
describes.

[Sprint 2 planning](Documents/Sprint_reports/Sprint_2/Sprint2_planning.md) ·
[Sprint 2 review](Documents/Sprint_reports/Sprint_2/Sprint2_Report.md)

## 6. Sprint 3 – UI implementation and CI

The terminal interface was finished in this sprint, following the Figma design,
along with a validator for package input.

The Jenkins pipeline was set up to run on every commit to main:

1. **Build** — `mvn clean verify` with Maven
2. **Test** — the JUnit suite, with results published to Jenkins
3. **Coverage** — the JaCoCo report, published and archived

The coverage goal was set in `pom.xml`: 80% of lines, 60% of branches. The
pipeline passed `-Djacoco.haltOnFailure=false`, so a shortfall did not fail the
build. Sprint 7 explains why that was a mistake.

The first Docker image was built and tested locally in this sprint.

[Sprint 3 planning](Documents/Sprint_reports/Sprint_3/Sprint3_Planning_Pakettimies.md) ·
[Sprint 3 review](Documents/Sprint_reports/Sprint_3/Sprint3_Report.md) ·
[Jenkins pipeline](Jenkinsfile)

## 7. Sprint 4 – Docker containerization

Docker exists here so that nobody has to install Java, Maven and MariaDB to try
the application.

The [Dockerfile](Dockerfile) packages the application including the JavaFX
interface. Only the application itself is containerized; MariaDB runs on the
host, and the container reaches it through `host.docker.internal`. There is no
compose file, because there is only one container.

The image was built locally, tested, tagged, and pushed to Docker Hub. The
Jenkins pipeline now builds it for `linux/amd64` and `linux/arm64` and publishes
it as `abdullah22hel/pakettimies:latest`.

The JavaFX GUI was also finished in this sprint, as a wrapper over the existing
CLI, so the core logic stayed in one place.

[Sprint 4 planning](Documents/Sprint_reports/Sprint_4/Sprint4_Planning_Pakettimies.md) ·
[Sprint 4 review](Documents/Sprint_reports/Sprint_4/Sprint4_Report_Pakettimies.md)

## 8. Sprint 5 – UI localization

The interface supports **English, Finnish, Arabic and Japanese**.

It uses Java's `ResourceBundle` and `Locale`. Every piece of interface text is a
key, and the translations live in one properties file per language under
`src/main/resources/i18n/`. `Messages.java` loads them. A key with no translation
shows as `!key!`, which is ugly on purpose — an empty button tells you nothing.

The language is picked in a dialog when the application starts, and from the
Settings menu in the CLI. From Sprint 6 on, the choice is saved in the user
account and restored at the next login.

**Kubernetes was not used.** The project ships a single container that talks to a
database on the host, and there was nothing to orchestrate.

[Localization documentation](Documents/Localization_Documentation.md) ·
[Sprint 5 review](Documents/Sprint_reports/Sprint_5/Sprint5_Report_Pakettimies.md)

## 9. Sprint 6 – Database localization

Sprint 5 translated the interface. The package names and descriptions still came
out of the database in one language.

We added a `package_translation` table with one row per package and language. Not
a column per language: that means altering the table every time a language is
added. The query uses a `LEFT JOIN` with `COALESCE`, so a package with no
translation shows its original text instead of nothing.

```sql
SELECT p.id, COALESCE(t.name, p.name) AS name
FROM package p
LEFT JOIN package_translation t
  ON t.package_id = p.id AND t.locale = ?
```

Tables are created by the application at startup, so there is no migration tool
and no versioned schema. Adding the translation table meant adding it to
`SetupHandler` and starting the application once.

This sprint also added user accounts with PBKDF2 password hashing, access control,
and a controller layer. Before it, the JavaFX class opened its own JDBC
connections. Moving that out is what made the logic testable without JavaFX.

[Sprint 6 review](Documents/Sprint_reports/Sprint_6/Sprint6_Report_Pakettimies.md)

## 10. Sprint 7 – Quality assurance

No new features. The sprint existed to find out whether what we had built
actually works.

**SonarQube**, version 9.9.8 Community, running locally in Docker. We scanned
once before changing anything so the comparison at the end would be real.

| Metric | 2 November | 14 November |
|---|---|---|
| Quality gate | Failed | Passed |
| Reliability | C — 2 bugs | A — 0 |
| Security review | E — 0% reviewed | A — 100% |
| Maintainability | A | A |
| Coverage on new code | 56.8% | 89.5% |
| Unit tests | 148 | 208 |
| Duplications | 0.0% | 0.0% |

The security rating moved from E to A without changing a line of code. The 11
hotspots were not defects; Sonar was asking a human to look at them, and until
somebody does the rating stays at E.

26 code smells are still open. Most of them ask to replace `System.out` with a
logger in `Main.java`, where `System.out` is the user interface and not debug
output. The rule is right in general and wrong for that file.

**Functional testing.** All 43 acceptance cases were run by hand on Windows
against a real MariaDB, in a separate database so nothing touched development
data. 35 passed, 6 failed, 1 was blocked and 1 was never run. There are 88
screenshots.

Eight defects were recorded. Nine usability problems and two of the bugs were
fixed and re-tested. Three bugs were left open on purpose, each with the reason
written down.

**Non-functional testing.** Usability against Nielsen's ten heuristics with a 0–4
severity scale. Portability through the Docker image — amd64 tested, arm64 still
untested because nobody on the team has an arm64 machine. Arabic and Japanese
rendering. Security through hashed passwords and access control.

No performance or load testing, and no JMeter. The test plan said so in advance
rather than leaving it unexplained.

[Test plan](Documents/Test_Plan.md) ·
[Acceptance test plan](Documents/Acceptance_Test_Plan.md) ·
[Results](Documents/UAT_evidence/UAT_Results.md) ·
[Bug tracker](Documents/Bug_Tracking.md) ·
[Fixes](Documents/Fix_Report.md) ·
[SonarQube review](Documents/sonar/Sonar_Code_Review.md) ·
[CI/CD evidence](Documents/static_analysis_report/) ·
[Sprint 7 review](Documents/Sprint_reports/Sprint_7/Sprint7_Report_Pakettimies.md)

## 11. Sprint 8 – Documentation and finalization

This README, rewritten to cover all eight sprints. The final class diagram. The
project presentation.

There is no API documentation, because the project has no API. It is a desktop
application and a CLI talking to a local database, with no network endpoint of
its own.

User documentation is the sections below plus the Help screen inside the
application, added in Sprint 7.

[Final class diagram](diagrams/sprint6/Pakettimies_UML_diagram.png) ·
[Sprint 8 report](Documents/Sprint_reports/Sprint_8/)

## 12. How to run the project

### Prerequisites

- JDK 17 or newer (the Docker image uses JDK 21)
- Maven
- MariaDB
- A graphical display. For the Docker image on Windows, an X server such as Xming

### Database

Create a database, for example `otp1_pacman`, and a user that can create tables
and read and write rows in it.

Create a `.env` file in the project root:

```dotenv
DB_URL=jdbc:mariadb://localhost:3306/otp1_pacman
DB_USERNAME=your_database_user
DB_PASSWORD=your_database_password
```

`.env.exm` is the example file. `.env` is in `.gitignore` and should stay there.

The application creates missing tables at startup. If the users table is empty it
also creates a seed user and a repository called `default`.

### Run the desktop application

```sh
mvn javafx:run
```

Pick a language, register an account, then open **Tools → Create repository**.
Choose an unused numeric repository ID, and use that ID in **Add package** along
with a new package ID, a name and a description. **Browse packages** shows the
result.

### Run the terminal interface

On Linux or macOS:

```sh
mvn compile dependency:copy-dependencies -DincludeScope=runtime
java -cp "target/classes:target/dependency/*" Main
```

On Windows, use a semicolon between the two classpath entries.

Start the desktop application once first if the database is new, so the tables
exist.

### Run the Docker image

Start Xming on display 0 and allow the container to connect. Then, from the
directory holding your `.env`:

```powershell
docker run --rm --env-file .env -e DISPLAY=host.docker.internal:0.0 -e DB_URL=jdbc:mariadb://host.docker.internal:3306/otp1_pacman abdullah22hel/pakettimies:latest
```

Package records persist in MariaDB. To keep files created with **Tools → Add**,
mount a host directory at `/data` and type `/data` in the directory field.

## 13. Testing instructions

```sh
mvn test          # run the tests and generate the JaCoCo report
mvn clean verify  # also check line and branch coverage
```

Tests run against in-memory H2 in MariaDB compatibility mode, so no database
server is needed. A separate run exercises the CLI with an unreachable database.

The coverage report is written to `target/site/jacoco/index.html`. The gate is
80% of lines and 60% of branches, set in [pom.xml](pom.xml).

`PackageManagerApp` is excluded from the gate. That exclusion is left over
from Sprint 7, when its four JavaFX tests were skipped for want of a display
and 353 of the 375 uncovered lines sat in that one file. The tests were fixed
in Sprint 8 and now run, so the exclusion no longer changes anything: the full
report covers 884 of 1074 lines and 237 of 327 branches, both above the gate.
The thresholds were never lowered. SonarQube has excluded the same class since
Sprint 6.

On headless Linux, Xvfb gives the JavaFX tests a display:

```sh
xvfb-run -a mvn clean verify
```

Jenkins publishes the test and coverage reports, then runs the SonarQube analysis
and builds the Docker image.

No performance testing was done.

The last pipeline run: 219 tests, 87.3% coverage, quality gate passed, all
four Jenkins stages green.

## 14. Repository structure

```
src/main/java/          application code
  PackageManagerApp     JavaFX desktop interface
  Main                  terminal interface
  controllers/          AuthController, PackageController
  services/             package, repository, version, dependency, user, JDBC
  models/               Package, Repository, Version, Dependency, Installation, Users
  database/             connection and table setup
  auth/                 password hashing and session
  i18n/                 message loading
  validation/           input validation
  fileControl/          file create and delete
  ui/                   console colours
src/main/resources/i18n/  the four translation files
src/test/java/          unit tests and acceptance harnesses
Documents/              sprint reports, test plans, results, bug tracker, Sonar review
diagrams/               ER, use case and class diagrams
Dockerfile              container image
Jenkinsfile             CI/CD pipeline
pom.xml                 Maven build, coverage gate, test configuration
```

## 15. Authors

Software Engineering Project, autumn 2026.

| Member | Main areas |
|---|---|
| Severi Kerkkä | Database, terminal interface, JavaFX, Jenkins pipeline, Docker image |
| Ville Valtasalo | Database and database tests, Japanese localization, CLI language selection |
| Abdullah Al-Tameemi | Database localization, authentication and access control, localization framework, SonarQube review, quality assurance |
| Farham Imam | Localization documentation, README |
| Kalle Toivonen | Documentation, Trello, ER and use case diagrams, validation *(sprints 1–4)* |
| Filip Vojnovic | Development *(sprints 1–3)* |
| Micael Raste | Scrum master *(sprint 1)* |