# Sprint 4 Planning – Pakettimies

## Sprint Goal
The goal of Sprint 4 is to finalize the Pakettimies prototype, containerize the project with Docker (including the new JavaFX GUI), push the Docker image to Docker Hub, and prepare the final presentation for sharing with classmates. The main focus of this sprint is on finishing and polishing the project rather than adding new features.

## Selected Product Backlog Items
* Finalize product functionality
* JavaFX GUI wrapper on top of the CLI
* File create/delete functionality
* Docker image (including GUI) and Docker Hub push
* Test the deployed image
* Final presentation and project sharing

## Planned Tasks / Breakdown

**Finalize product functionality**
Ensure all planned features (CLI package/repository management, file create/delete, dependency handling, database operations) are fully implemented and operational. Fix remaining bugs and verify business logic, data input/storage/retrieval, and error handling.

**JavaFX GUI wrapper**
Continue and finalize the JavaFX GUI built on top of the existing CLI, making sure the GUI correctly calls the underlying CLI functionality (including the new file create/delete operations) and that the UI components render and respond correctly.

**File create/delete functionality**
Verify and finalize the ability to create and delete files through the CLI, and confirm this works correctly when triggered from the GUI as well.

**Docker image and Docker Hub**
Create a Dockerfile that containerizes the application, including the JavaFX GUI. Build and test the image locally, create a Docker Hub account if not already done, tag the image, and push it to Docker Hub. Verify the image is publicly available.

**Test the deployed image**
Set up and test the image in a suitable deployment environment (e.g. Docker Play) to confirm it runs correctly outside the local machine.

**Final presentation and project sharing**
Prepare the presentation (slides) and a product walkthrough covering the functional application, the Docker image/Docker Hub link, test deployment results, and the main user flow and features. Collect and address peer feedback, and finalize GitHub (README, documentation) and Trello/Jira before the final demonstration.

## Team Capacity & Assumptions
The team members are available throughout the sprint!

## Definition of Done
A task is considered complete when the application (CLI and GUI) works without errors, the Docker image builds, runs, and is available on Docker Hub, the deployed image has been tested, the presentation is ready, and all documentation and updates are committed to GitHub and tracked in Trello.
