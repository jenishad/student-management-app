Whenever a developer pushes code to GitHub, Jenkins automatically triggers the pipeline, downloads the source code, installs Maven dependencies, runs tests, builds the Spring Boot application, creates a Docker image, pushes it to Docker Hub, and deploys the application to AWS EC2.
Project Architecture:
Developer
    |
    | Git Push
    v
GitHub Repository
    |
    | GitHub Webhook
    v
Jenkins EC2
    |
    |-- Checkout Code
    |-- Install Dependencies
    |-- Run Tests
    |-- Build Spring Boot JAR
    |-- Build Docker Image
    |
    v
Docker Hub
    |
    | Push Docker Image
    v
Application EC2
    |
    |-- Pull Docker Image
    |-- Stop Old Container
    |-- Remove Old Container
    |-- Run New Container
    |
    v
Spring Boot Application
    |
    | Port 8085
    v
Verify Deployment

Verify installations:
java -version
mvn -version
git --version
docker --version

Install Maven Dependencies- mvn clean install -DskipTests

Run Unit Tests- mvn test

Build Spring Boot Application- mvn clean package -DskipTests

Build Docker Image- docker build -t student-app .

Run Docker Container:
docker run -d \
  --name student-container \
  --restart unless-stopped \
  -p 8085:8085 \
  student-app

Check Running Container- docker ps

