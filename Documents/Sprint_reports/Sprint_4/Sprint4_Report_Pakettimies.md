# Sprint 4 Report – Pakettimies

## Sprint Goal
The goal of Sprint 4 was to finalize the Pakettimies prototype, containerize the project (including the JavaFX GUI) with Docker, push the Docker image to Docker Hub, test the deployed image, and prepare the final presentation for sharing the project with classmates.

## Completed User Stories / Tasks
* Created the Sprint 4 planning.
* Finalized the product functionality: all planned CLI features (package and repository management, dependency handling, database operations) are implemented and operational.
* Implemented file create and delete functionality in the CLI.
* Built and finalized the JavaFX GUI wrapper on top of the CLI, so the GUI calls the same underlying functionality.
* Fixed remaining bugs and verified business logic, data input, storage, retrieval, and error handling.
* Created a Dockerfile that containerizes the application, including the JavaFX GUI, built the image with `docker build`, and tested it locally with `docker run`.
* Created a Docker Hub account, tagged the image with the username and a version number, and pushed it to Docker Hub.
* Tested the deployed image in Docker Play / a suitable deployment environment.
* Prepared the final presentation and product walkthrough.
* Updated documentation and the README, and updated the sprint reports in GitHub.
* Committed all code changes to the GitHub repository and updated the Trello board with completed tasks.

## Demo Summary
In the demo review, we demonstrated the finished Pakettimies application, including the CLI and the JavaFX GUI built on top of it, and showed the main user flow and key features such as creating and deleting files and managing packages. We presented the Docker image, the Docker Hub link, and the test deployment results, and showed the Jenkins pipeline and JaCoCo coverage report from earlier sprints. Each team member clearly described their individual contributions and the challenges overcome. We also ensured that all recent changes were committed to GitHub and that the project's progress and task status were properly reflected on Trello.

## What Went Well
The GUI was successfully built on top of the existing CLI, which kept the core logic in one place and made the application easier to maintain. The Docker image built and ran correctly, and publishing it to Docker Hub made the project easy to share and deploy. The earlier work on MariaDB, testing, and the Jenkins pipeline gave a stable base for finalizing the project. Good coordination among team members and updated GitHub and Trello helped in tracking progress.

## What Could Be Improved
Team member attendance could be improved like always. 

## Final Project Status
The project is finalized and ready for the final demonstration: the application is functional, the Docker image is available on Docker Hub, the documentation and README are complete, and the final presentation is prepared.

---

### Time Spent by Each Member

| Team Member Name | Assigned Tasks | Time Spent (hrs) | In-class tasks |
|---|---|---|---|
| [Kalle Toivonen] | [Documentation, Trello, Sprint report and planning, Code testing and making the presentation] | [7] | Submitted |
| [Severi Kerkkä] | [JavaFX, Graphical Docker image] | [6] | Submitted |
| [Name] | [Task] | [Time] | Submitted / Not Submitted |
| [Name] | [Task] | [Time] | Submitted / Not Submitted |
