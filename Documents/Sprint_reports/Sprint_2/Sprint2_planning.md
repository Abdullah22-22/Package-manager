# Sprint 2 Planning – Pakettimies

## Sprint Goal
The goal of Sprint 2 is to build the technical foundation of the Pakettimies project by implementing the database using MongoDB, developing the backend logic (CRUD operations) with Java and Maven, and integrating development tools such as unit testing (JUnit) and code coverage reporting (JaCoCo).

## Selected Product Backlog Items
* Database creation (MongoDB)
* Database collections
* CRUD (database functionality testing)
* Unit tests
* Maven dependencies
* Code coverage report (JaCoCo)

## Planned Tasks / Breakdown

**Database creation**
This task includes setting up the MongoDB database (using a free small cluster, e.g. MongoDB Atlas) and configuring the database connection (MongoDB Java Driver) in the Java/Maven project so the application can communicate with the database.

**Database collections**
This task involves creating the collections identified in the data model (e.g. users, repositories, packages, versions, installations, dependencies), defining the document structure and relationships between them.

**CRUD (database functionality testing)**
We implement and test the core Create, Read, Update, and Delete operations against the database to confirm that the collections and connection work correctly before building further backend logic on top of it.

**Unit tests**
This task involves writing JUnit tests for the core backend logic, following naming and structure best practices, and committing the test files to the GitHub repository.

**Maven dependencies**
This task involves setting up and managing the required dependencies and plugins in `pom.xml` (e.g. MongoDB Java Driver, JUnit, JaCoCo) to ensure the project builds and runs correctly.

**Code coverage report (JaCoCo)**
This task involves integrating JaCoCo into the Maven project, running the unit tests to generate a code coverage report, and publishing the report so coverage of critical logic can be tracked.

## Team Capacity & Assumptions
The team members are available throughout the sprint and have basic knowledge of Java, Maven, and MongoDB. In-class sessions support the sprint tasks, including finalizing the data model, writing JUnit tests, and generating the JaCoCo coverage report.

## Definition of Done
A task is considered complete when the code works without errors, the database and CRUD operations are functional, unit tests pass with a generated JaCoCo report, and all updates are committed to GitHub and tracked in Trello.
