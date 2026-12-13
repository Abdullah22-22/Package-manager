# Sprint 2 Report – Pakettimies

## Sprint Goal
The goal of Sprint 2 was to build the technical foundation of the Pakettimies project by implementing the database using MariaDB, developing the backend logic (CRUD operations) with Java and Maven, and integrating development tools such as unit testing and code coverage reporting.

*Note: We initially set up the database using MongoDB, but switched to MariaDB since a relational database was required for the project.*

## Completed User Stories / Tasks
* Created the Sprint 2 planning.
* Designed the data model (ER diagram: User, Repository, Package, Version, Installation, Dependency).
* Initially implemented the database in MongoDB with schema validation, then migrated the design to MariaDB tables to meet the relational database requirement.
* Set up the MariaDB database and configured the JDBC connection in VS Code.
* Tested CRUD operations against the tables to confirm the database structure works correctly.
* Configured Maven dependencies for unit testing and wrote unit tests for the core application logic.
* Integrated JaCoCo for code coverage testing and generated a code coverage report.
* Committed all code changes to the GitHub repository and updated the Trello board with completed tasks.

## Demo Summary
In the demo review, we demonstrated our project's readiness by presenting the MariaDB database structure and stored data, and running unit tests to verify system functionality. We also explained how Maven is used for dependency management and the build process, and shared the JaCoCo report to highlight our code coverage. Each team member clearly described their individual contributions to the project. In addition, we ensured that all recent changes were committed and updated on GitHub, and that our project progress and task status were properly reflected on Trello.

## What Went Well
The database design and implementation in MariaDB went smoothly once we switched from MongoDB, and the earlier ER diagram made the migration straightforward. Unit tests were completed and executed properly, ensuring reliable system functionality. Maven dependency management and the build process worked efficiently without major issues. The JaCoCo coverage report was generated successfully, reflecting good test coverage. Good coordination among team members and updated GitHub and Trello helped in tracking progress and maintaining project organization.

## What Could Be Improved
Although the project progressed well, there are still some areas that can be improved. Some team members could dedicate more time to the project.

## Next Sprint Focus
In next Sprint, we will extend the functional prototype with remaining features, integrate Jenkins for CI/CD, expand automated unit and coverage testing, prepare the application for functional review, and build and test a Docker image locally.

---

### Time Spent by Each Member

| Team Member Name | Assigned Tasks | Time Spent (hrs) | In-class tasks |
|---|---|---|---|
| [Severi] | [database, initial TUI creation, figman mukainen UX alku, general support]] | [18] | Submitted|
| [Ville]  | [Database, Database tests(jupiter+added jacoco)] | [10] | Submitted |
| [Kalle]  | [Database, ER-Diagram, Trello, Use case diagram, Tests, Velho] | [12] | Submitted |
| [Filip]  | [Task] | [Time] | Submitted / Not Submitted |
| [Micael] | [scrum master (olevinaan)] | [0] | Submitted / Not Submitted |
