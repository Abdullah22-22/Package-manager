# Sprint 6 Report – Pakettimies

## Sprint Goal
The goal of Sprint 6 was to move localization from the interface into the database, so package names and descriptions can be translated too, and to check and clean the code we already had with a static analysis tool.

## Completed User Stories / Tasks
* Added a new `package_translation` table. It holds one row per package and language, so we do not need a new column for every language.
* Added a localized query with `LEFT JOIN` and `COALESCE`. If a package has no translation for the selected language, the app shows the original text.
* Added user accounts with registration and login. Passwords are hashed with PBKDF2 and a random salt.
* Added a new startup flow: first the language, then login, register or continue as a guest.
* Added access control. Reading is open for everyone, writing needs an account, and a user can only change their own repository.
* Saved the selected language in the user account, so the app opens in that language the next time.
* Added a controller layer (`AuthController`, `PackageController`). The CLI and the GUI do not call the services directly any more.
* Ran a SonarQube scan before changing anything, and a second scan at the end.
* Reviewed all 11 security hotspots and wrote the reason for each one. The security rating went from E to A.
* Marked the 2 reported bugs as false positives and wrote why.
* Moved the console colours into a new `ui.ConsoleStyle` class and split the long `showTools` method in the CLI.
* Merged the two file screens in the GUI into one method and fixed the broad `catch (Exception)` blocks.
* Fixed a real bug we found while reading the code. Japanese was written as `"jp"`, which is not a valid language tag, so Japanese never worked in the GUI.
* Added 11 unit tests for `AuthController`. Coverage on new code went from 56.8% to 89.5%.
* Updated the Jenkins pipeline so it works on Windows and on Linux.
* Wrote the SonarQube code review report with the before and after screenshots.
* Updated the ER diagram and the UML class diagram, and added the Sprint 6 parts to the README.

## Demo Summary
The demo shows the same package first in English and then in Arabic, loaded from the translation table. It also shows the startup flow with the language selection and the login screen, and that a guest can browse everything while the write buttons stay disabled. In SonarQube we compare the first scan from 2 November with the last one: the quality gate goes from failed to passed and all four ratings are A. The Jenkins pipeline is shown with all four stages green, including the Docker image push.

## What Went Well
Running the first SonarQube scan before we changed anything was a good decision, because the comparison at the end is real. The separate translation table also worked well: to add a new language we only add rows, we do not change the table. Moving the database calls out of the GUI into the controllers made testing much easier, and the new tests were quick to write because the controllers do not need JavaFX. Reviewing the security hotspots took about twenty minutes and moved the rating from E to A without changing any code.

## What Could Be Improved
The CLI still has no login and is read-only, so the controller layer is only used by the GUI. Overall coverage is 68%, still under the 80% gate, so the coverage check is still turned off in the build. There are 26 code smells left. Most of them ask to replace `System.out` with a logger, but in the CLI `System.out` is the user interface and not debug output, so that rule does not fit there. We should still mark them in SonarQube with the reason instead of leaving them open. We should also have added the analyser in the first sprint. Most of the 125 old code smells would have been a two minute fix on the day they were written.

---

### Time Spent by Each Member

| Team Member Name | Assigned Tasks | Time Spent (hrs) | In-class tasks |
|---|---|------------------|---|
| [Severi Kerkkä] | [Task] | [Time] | Submitted / Not Submitted |
| [Ville Valtasalo] | [Task] | [Time] | Submitted / Not Submitted |
| [Abdullah22-22] | [Database localization, authentication and access control, SonarQube review, code clean-up, Jenkins pipeline, diagrams] | [Time] | Submitted |
| [farhamim222] | [Task] | [Time] | Submitted / Not Submitted |
