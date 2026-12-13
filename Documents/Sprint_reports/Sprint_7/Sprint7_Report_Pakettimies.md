# Sprint 7 Report – Pakettimies

## Sprint Goal
Sprint 7 adds no new features. The goal was to prove that what we already built
actually works: run every acceptance test case, write down what fails, check
the app against usability heuristics, fix what is worth fixing, and finish the
sprint with a build that passes on its own instead of one that passes because a
check is turned off.

## Completed User Stories / Tasks
* Wrote the test plan before any testing started, so the order of work was
  decided in advance. The important rule in it is that the Sonar scan and the
  final test run come after the fixes, not before.
* Created a separate test database, `otp1_pacman_uat`, so the acceptance tests
  never touched our development data.
* Ran all 43 acceptance test cases by hand on Windows against a real MariaDB.
  Result: 35 passed, 6 failed, 1 blocked, 1 not run. Every case has evidence,
  88 screenshots in total.
* Wrote the bug tracking table with 8 defects, each with steps to reproduce, a
  severity and a screenshot. It also lists four questions that are not bugs but
  decisions for the Product Owner.
* Did the heuristic evaluation against Nielsen's ten heuristics with a 0 to 4
  severity scale. Every finding was checked against the source code before it
  was written down. Each member submitted an individual report.
* Fixed nine usability problems from the evaluation: a confirmation dialog
  before deleting a package or a file, a real connection check on the Status
  screen instead of a hardcoded "ONLINE", proper error messages instead of raw
  SQL, a dropdown for removing packages instead of typing an ID, a Help screen,
  Enter to submit forms, grouped buttons on the Tools screen, and a real message
  when the login fields are empty.
* Fixed BUG-01 and BUG-02 on the way. Two Finnish strings were sitting in the
  English properties file, and the "Testis" button was never translated in any
  language. Also fixed four older typos in the Japanese file.
* Re-tested the cases the fixes could have touched. AT-13 and AT-25 went from
  Fail to Pass, AT-14 is partly fixed, AT-06 still passes.
* Left BUG-03, BUG-06 and BUG-08 unfixed on purpose and wrote the reason for
  each one instead of quietly closing them.
* Ran the final `mvn verify`. All 210 tests passed but the build failed on the
  JaCoCo gate at 0.64 line and 0.57 branch coverage. The report showed that 353
  of the 375 uncovered lines were in one class, `PackageManagerApp`, whose tests
  are skipped when there is no display. That class is now excluded from the
  coverage gate only, with the thresholds left unchanged, and the build passes.
* Cleaned up Trello. Everything still open was moved onto a separate Backlog
  board so that no open item lives only inside a document.
* Rewrote the README with the setup steps, the Docker command for Windows, how
  to run the tests, and links to every document.
* Ran the final Jenkins build and the final SonarQube scan after the fixes, and
  saved the screenshots.

## Demo Summary
The demo starts with the deletion flow, because that was the worst finding of
the sprint: pressing Remove now asks for confirmation and shows the package name
instead of its ID, and Cancel really does leave the row in the database. Then
the Status screen, with MariaDB stopped while the app is running, so it switches
to Not Ready and back to ONLINE without a restart. After that the error messages,
by trying to create a repository with an ID that already exists: the app used to
print the raw database error with the connection number, now it says that the ID
is already in use. Finally the Help screen and a full `mvn verify` run ending in
BUILD SUCCESS.

## What Went Well
Writing the test plan first turned out to be worth the hour it took. It decided
the order of the work, and it listed the risks before we hit them, including the
one that mattered most: that a green Jenkins build never proved anything about
coverage.

Doing the acceptance tests before the heuristic evaluation was also the right
way round. By the time we looked at usability we already knew the app well, and
every finding could be checked against the code instead of guessed at. Two
claims were dropped during that check because the code did not support them.

The fixes were small and each one was re-tested by hand on the same day it was
written. None of them needed a change in the services or the database, which is
a good sign about the structure from Sprint 6.

Keeping an honest record worked better than a tidy one. BUG-05 stopped
reproducing and we never fixed it. Instead of claiming a fix we wrote down both
possible explanations and said we cannot tell which is right.

## What Could Be Improved
Two of the 43 cases never produced a real result. AT-09 needed a small test
harness and AT-35 needed a run configuration for the old CLI, and neither was
set up in time. Both are now on the backlog, but they should have been done
during the sprint.

`mvn verify` had never been run in full before this sprint. The Jenkins pipeline
passes `-Djacoco.haltOnFailure=false`, which means the coverage gate has been
failing quietly for a long time and nobody saw it. Turning a check off is worse
than not having it, because it looks like it is working.

The unit tests run on H2, not MariaDB, so a green build says nothing about the
real database. That is why 43 cases had to be run by hand, which took two days.
Some of them could be automated.

The JavaFX tests are skipped whenever there is no display, so the view class can
never be covered. Excluding it from the gate is honest and documented, but the
real answer is TestFX and a virtual display, and that is a sprint of its own.

The arm64 Docker image is still untested because nobody on the team has an arm64
machine.

---

### Time Spent by Each Member

| Team Member Name | Assigned Tasks | Time Spent (hrs) | In-class tasks |
|---|---|------------------|---|
| [Severi Kerkkä] | [Task] | [Time] | Submitted / Not Submitted |
| [Ville Valtasalo] | [Task] | [Time] | Submitted / Not Submitted |
| [Abdullah22-22] | [Test plan, acceptance testing of 43 cases, bug tracking table, heuristic evaluation, fixes and re-testing, final unit test run, backlog refinement] | [Time] | Submitted |
| [farhamim222] | [Task] | [Time] | Submitted / Not Submitted |
