# IssueFlow - Build and Run Instructions

## Prerequisites
* Java 21
* Docker & Docker Compose (for the PostgreSQL instance)

## 1. Install Dependencies
The project uses the Maven wrapper. To download and resolve all required dependencies, run:
`./mvnw dependency:resolve`

## 2. Start the Database
Run the provided Docker Compose file to spin up the local PostgreSQL database:
`docker-compose up -d`

## 3. Build the Project
Compile the code, resolve dependencies, and package the application:
`./mvnw clean install`
(Note: This will also execute the test suite).

## 4. Run the Application
Start the Spring Boot backend server:
`./mvnw spring-boot:run`

The REST API will now be available at `http://localhost:8080`.

## 5. Run the Tests
To execute the unit and integration tests (which run on an isolated H2 in-memory database using the test profile):
`./mvnw test`