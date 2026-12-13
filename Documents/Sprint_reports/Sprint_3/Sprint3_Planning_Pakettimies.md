# Sprint 3 Planning – Pakettimies

## Sprint Goal
The goal of Sprint 3 is to integrate Jenkins for CI/CD, expand automated unit and coverage testing through the pipeline, build and test a local Docker image, and prepare the application for a functional review.

## Selected Product Backlog Items
* Jenkins CI/CD pipeline
* Automated unit tests and JaCoCo coverage in the pipeline
* Docker image (local)
* Functional review readiness

## Planned Tasks / Breakdown

**Jenkins CI/CD pipeline**
Set up a Jenkins pipeline that checks out code from GitHub, builds with Maven, runs JUnit tests, and generates a JaCoCo coverage report on each commit to the main branch. Optionally configure email notifications for build success/failure.

**Automated unit tests and JaCoCo coverage**
Review and expand the existing JUnit test suite where needed, and confirm that the JaCoCo report is generated and published automatically through the Jenkins pipeline.

**Docker image (local)**
Create a Dockerfile for the project and test that the image builds and runs correctly on the local machine with Docker Desktop.

**Functional review readiness**
Verify the application works end-to-end, all main features are demonstrable, backend and any frontend/UI parts are integrated, and documentation is updated. Gather evidence of team contributions (commit logs, task assignments) and update GitHub and Trello.

## Team Capacity & Assumptions
The team members are available throughout the sprint and have basic knowledge of Java, Maven, MariaDB, Jenkins, and Docker. In-class sessions support the sprint tasks, including setting up the Jenkins pipeline and preparing the Docker image.

## Definition of Done
A task is considered complete when the Jenkins pipeline successfully builds, tests, and reports on commits, the Docker image runs locally, the application is ready to demonstrate end-to-end, and all updates are committed to GitHub and tracked in Trello.

