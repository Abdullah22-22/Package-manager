# Sprint 8 Report – Pakettimies

## Sprint Goal
The last sprint. No new features. The goal was to finish the documentation, get
the whole pipeline green on the code we actually have, and prepare the final
presentation.

## Completed User Stories / Tasks
* Rewrote the README from scratch so it covers all eight sprints, with a section
  per sprint linking to that sprint's planning and review report.
* Renamed `sprint3 report` to `Sprint3_Report.md`. It had a space and no
  extension, so GitHub showed it as raw text instead of rendering it.
* Fixed the Docker stage. The Dockerfile ran the full test suite inside the
  image build, and under arm64 emulation a JavaFX test timed out after 15
  seconds. The tests already run in the pipeline before the image is built, so
  the image now builds with `-DskipTests`.
* Removed the `catchError` around the SonarQube stage. It turned a failure into
  a yellow warning, which looks like the stage worked.
* Found and fixed a real bug on the way. SonarQube reported two possible
  `NullPointerException`s in `Main.java`. They were not false positives:
  `readLine()` returns `null` when the input ends, and `addPackage()` called
  `idText.trim()` on it. `NumberFormatException` does not catch an NPE, so the
  CLI would crash instead of exiting quietly. Added the same null guard the
  other methods already use.
* Ran the full pipeline on the current code. All four stages green: checkout,
  build and test, SonarQube, and the multi-platform Docker image push.
* Ran a fresh SonarQube scan. Four A ratings and zero bugs.
* Prepared the final presentation.

## Demo Summary
The demo is the pipeline itself. Jenkins build #17 with all four stages green,
the coverage report at 82% lines and 70% branches, and the SonarQube summary
with the quality gate passed and no bugs left. After that the application, the
same walkthrough as the Sprint 7 demo: the language dialog, creating a
repository and a package, translating it into Arabic, and the confirmation
dialog before a delete.

| | |
|---|---|
| Unit tests | 219, none skipped |
| Line coverage | 82.16% |
| Branch coverage | 70.75% |
| Quality gate | Passed |
| Bugs | 0 |
| Security hotspots | 100% reviewed |
| Duplications | 0.0% |

## What Went Well
The pipeline finally tells the truth. Three things were hiding failures: the
Jenkins coverage flag, the `catchError` around Sonar, and tests running inside
the Docker build where they could time out. All three are gone, and a red build
now means something is actually wrong.

The JavaFX tests run again, which we did not expect. In Sprint 7 they were
skipped for want of a display, and we excluded the view class from the coverage
gate because of it. The tests were fixed this sprint, so the full report now
covers 884 of 1074 lines and passes the gate without needing the exclusion at
all.

Taking the two SonarQube bugs seriously was worth it. The easy move was to mark
them false positive, since we had done exactly that with two others in Sprint 6.
We read the code first, and they turned out to be real. The fix was three lines.

## What Could Be Improved
We lost almost an hour to a Jenkins credential. The ID field wants a name, not
the token, and we filled it in wrong three times. The error message says only
that the entry was not found, which is true and completely unhelpful.

Writing the README last meant writing eight sprints from memory and from old
reports. A paragraph per sprint, written at the end of that sprint, would have
been quicker and more accurate.

We only ran a full scan at the end of the sprint. Running one after every merge
would have caught the two `Main.java` bugs the day they appeared instead of on
the last day of the project.

## Final Project Status
The application is finished and the pipeline is green. The Docker image is on
Docker Hub for amd64 and arm64. The documentation covers all eight sprints.

Still open, and all of it on the backlog board: AT-09 and AT-35 never produced a
real test result, BUG-03, BUG-06 and BUG-08 are open with written reasons, the
arm64 image builds but nobody has an arm64 machine to run it on, and four
questions are waiting for the Product Owner.

---

### Time Spent by Each Member

| Team Member Name | Assigned Tasks | Time Spent (hrs) | In-class tasks |
|---|---|------------------|---|
| [Severi Kerkkä] | [Task] | [Time] | Submitted / Not Submitted |
| [Ville Valtasalo] | [Task] | [Time] | Submitted / Not Submitted |
| [Abdullah22-22] | [README, pipeline fixes, null guard in Main, final Jenkins and SonarQube runs, presentation] | [Time] | Submitted |
| [farhamim222] | [Task] | [Time] | Submitted / Not Submitted |
