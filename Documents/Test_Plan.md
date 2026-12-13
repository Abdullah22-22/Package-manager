# Test Plan – Sprint 7

Written by: _Abdullah Al-Tameemi_

Date: 19.11.2026

## Why this plan

Sprint 6 was about building things. In Sprint 7 we stop adding features and
test what we have. This plan says what we test, on which machines and with
which tools. The actual test cases are in `Acceptance_Test_Plan.md`, so I
don't repeat them here.

## What we test

We test the whole app, both the GUI and the old CLI version. The main things are:

- registering, logging in and out, and guest mode
- adding, viewing and deleting repositories and packages
- creating and deleting files with the file tools
- the four languages (English, Finnish, Arabic, Japanese), mainly to see that
  the texts show up and Arabic and Japanese render properly
- that data really ends up in the database and the foreign keys hold
- the Docker image
- how easy the app is to use (heuristic evaluation)
- code quality with SonarQube

We don't do performance or load testing. We also only test on Windows, because
that's what all of us use.

## How we test it

Unit tests: we run `mvn verify`. This runs the JUnit 5 tests on an H2
database and makes the JaCoCo coverage report. Coverage has to be at least 80%
for lines and 60% for branches, as set in `pom.xml`.

Acceptance tests: we go through the 43 cases in `Acceptance_Test_Plan.md` by
hand and mark each one Pass, Fail or Blocked. These are run against a real
MariaDB database, not H2.

Heuristic evaluation: we go through the app and check it against Nielsen's
10 usability heuristics. Results go to `Heuristic_Evaluation.md`.

Sonar and Jenkins: at the very end we run a final Sonar scan and a Jenkins
build that also pushes the Docker image. Screenshots go into the CI/CD report.

## Machines and tools

| | |
|---|---|
| OS | Windows (all team members) |
| Java | JDK 17 or newer |
| Build | Maven |
| Database | MariaDB, a separate test database (not the one we develop with) |
| Unit tests | JUnit 5, H2, JaCoCo |
| CI/CD | Jenkins, Docker, Docker Hub |
| Code quality | SonarQube, running in Docker on localhost:9000 |
| Docker GUI | Xming as the X server |

## In what order

1. Write this test plan.
2. Run the 43 acceptance test cases.
3. Put every failure in `Bug_Tracking.md`.
4. Do the heuristic evaluation.
5. Fix what is worth fixing, and run those test cases again. For the bugs
   we leave, we write why.
6. Run `mvn verify` one last time.
7. Clean up Trello so the user stories match the app we have now.
8. Run the Jenkins build and the final Sonar scan, and take screenshots.
9. Put everything into the sprint report.

The Sonar scan and the final test run have to come after the fixes. If we
scan the code and then fix something the next day, the scan doesn't match
the code anymore.

## Bugs

Every bug goes into `Bug_Tracking.md` with what happened, when, who found it
and if it's fixed. If we decide not to fix something, we write down why.
We use three levels:

- Critical: data gets lost, or a user can change something they shouldn't
- Major: one of the main features doesn't work
- Minor: looks wrong, but the app still works

## When we're done

- every one of the 43 cases has a result
- no Critical bugs are left open, and any open Major bug has a reason written down
- `mvn verify` passes and coverage is at least 80% / 60%
- Sonar shows A grades (B is the lowest we accept)
- Jenkins is green and the Docker image is pushed

## Things to watch out for

While reading through the project I noticed a few things that can cause
trouble:

- Jenkins runs with `-Djacoco.haltOnFailure=false`, so a green build doesn't
  mean coverage was enough. We have to look at the JaCoCo report ourselves.
- The unit tests use H2, not MariaDB. That's why the acceptance tests have to be
  done on a real MariaDB.
- If there's no display, the GUI tests get skipped. If that happens we write it down.
- Jenkins builds the Docker image for amd64 and arm64, but we probably don't
  have an arm64 machine to test it on. That case will likely be Blocked.
- Two problems we already know about: registration doesn't check if the email
  is valid (AT-08), and the CLI lets you add packages without logging in (AT-35).
