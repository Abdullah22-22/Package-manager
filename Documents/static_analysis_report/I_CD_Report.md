# CI/CD and static analysis

Sprint 8 — Pakettimies
Date: 3 December 2026

This is the final pipeline run and the final SonarQube scan, both on the code
that is in `main` right now. The screenshots are from Jenkins build #17 and the
scan it triggered.

## The pipeline

Jenkins runs four stages on every build. The pipeline is in
[Jenkinsfile](../../Jenkinsfile).

1. **Checkout** — pull `main` from GitHub
2. **Build and Test** — `mvn -B clean verify`, then publish the test results and
   the JaCoCo coverage report
3. **SonarQube Analysis** — scan the code and import the JaCoCo XML
4. **Build and Push Docker Image** — build for `linux/amd64` and `linux/arm64`
   with buildx and push to Docker Hub

![Jenkins stage view](images/jenkins_stages.png)

All four green, nine and a half minutes end to end. Most of that is the arm64
image, which builds under emulation.

## Tests and coverage

![Coverage report](images/jenkins_coverage.png)

| | |
|---|---|
| Unit tests | 219, none skipped |
| Line coverage | 82.16% (884 of 1074) |
| Branch coverage | 70.75% (237 of 327) |
| Class coverage | 96.88% |

The gate in [pom.xml](../../pom.xml) wants 80% of lines and 60% of branches.
Both pass.

`PackageManagerApp` is still excluded from the gate. That exclusion comes from
Sprint 7, when its four JavaFX tests were skipped for want of a display. The
tests were fixed in Sprint 8 and now run, so the numbers above already include
that class and the exclusion no longer changes the result.

## SonarQube

SonarQube 9.9.8 Community, running locally in Docker.

### New code

![SonarQube new code](images/sonar_new_code.png)

### Overall code

![SonarQube overall code](images/sonar_overall.png)

| | New code | Overall |
|---|---|---|
| Quality gate | Passed | Passed |
| Bugs | 0 — A | 0 — A |
| Vulnerabilities | 0 — A | 0 — A |
| Security hotspots | 100% reviewed — A | 100% reviewed — A |
| Code smells | 25 — A | 125 — A |
| Coverage | 87.1% | 87.3% |
| Duplications | 0.0% | 0.0% |

Four A ratings and the gate passed.

## What we changed to get here

The build was not green at the start of the sprint. Three things were wrong, and
all three were hiding failures rather than causing them.

**The Jenkins coverage flag.** The pipeline passed
`-Djacoco.haltOnFailure=false`, so a coverage shortfall never failed the build.
It is gone, and the gate now has teeth.

**The `catchError` around Sonar.** A failing scan came out as a yellow warning,
which reads like the stage worked. Removed. If Sonar fails now, the build is
red.

**Tests inside the Docker build.** The Dockerfile ran the full suite again
during the image build. Under arm64 emulation everything runs about twenty times
slower, and a JavaFX test that waits 15 seconds timed out. The tests already run
in stage 2, so the image now builds with `-DskipTests`.

While fixing the Sonar stage we also found two real bugs. SonarQube reported
possible `NullPointerException`s in `Main.java`, and they were not false
positives: `readLine()` returns `null` when the input ends, and `addPackage()`
called `idText.trim()` on it. `NumberFormatException` does not catch an NPE, so
the CLI crashed instead of exiting quietly. Three lines fixed both, and that is
why Reliability is A above.

## What is still open

125 code smells, about two days of estimated debt. Most of them are the same
rule repeated: *replace this use of `System.out` by a logger*, all from
`Main.java`. In the command line interface `System.out` is the user interface,
not debug output. A logger would send the menu to a log file and leave the user
looking at a blank screen. The rule is right in general and wrong for that file.

The rest are small: a few long methods, some literals that could be constants.
Worth doing, not worth touching working code in the last week of the project.

## Links

- [Jenkins pipeline](../../Jenkinsfile)
- [Dockerfile](../../Dockerfile)
- [Maven build and coverage gate](../../pom.xml)
- [SonarQube review from Sprint 6](../sonar/Sonar_Code_Review.md), with the
  before and after of the first clean-up
