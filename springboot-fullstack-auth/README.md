# Spring Boot Full-Stack Login/Register Example

This project contains:
- Backend: Spring Boot (Maven) REST API for register/login using PostgreSQL and JPA.
- Frontend: Static HTML/CSS/JS served by Nginx.
- Dockerfiles for backend and frontend.
- Kubernetes manifests for backend, frontend, and PostgreSQL.
- Unit tests using JUnit 5 + Mockito.

## How to run locally (manual development)
### Prerequisites
- Java 17, Maven, Docker (optional), kubectl & a Kubernetes cluster (optional), Docker BuildKit recommended.

### Run backend locally
1. Start PostgreSQL (local or Docker). Example Docker:
   ```
   docker run --name auth-postgres -e POSTGRES_DB=authdb -e POSTGRES_USER=authuser -e POSTGRES_PASSWORD=authpass -p 5432:5432 -d postgres:15
   ```
2. Configure `src/main/resources/application.properties` or set environment variables:
   - `SPRING_DATASOURCE_URL` (default: jdbc:postgresql://postgres:5432/authdb)
   - `SPRING_DATASOURCE_USERNAME` (default: authuser)
   - `SPRING_DATASOURCE_PASSWORD` (default: authpass)
3. Build & run:
   ```
   mvn -f backend/pom.xml clean package
   java -jar backend/target/backend-0.0.1-SNAPSHOT.jar
   ```
   Backend listens on port 8080.

### Run frontend locally
Open `frontend/index.html` in your browser (or build container described below). The forms expect the backend at `http://backend:8080/api/auth` when running in k8s; for local testing change to `http://localhost:8080/api/auth` inside the JS.

## Docker (containerized)
From project root:
- Build backend:
  ```
  docker build -t spring-auth-backend:latest -f backend/Dockerfile backend
  ```
- Build frontend:
  ```
  docker build -t spring-auth-frontend:latest -f frontend/Dockerfile frontend
  ```
- Run Postgres:
  ```
  docker run --name auth-postgres -e POSTGRES_DB=authdb -e POSTGRES_USER=authuser -e POSTGRES_PASSWORD=authpass -p 5432:5432 -d postgres:15
  ```
- Run backend:
  ```
  docker run --name backend --link auth-postgres -e SPRING_DATASOURCE_URL=jdbc:postgresql://auth-postgres:5432/authdb -e SPRING_DATASOURCE_USERNAME=authuser -e SPRING_DATASOURCE_PASSWORD=authpass -p 8080:8080 spring-auth-backend:latest
  ```
- Run frontend:
  ```
  docker run --name frontend -p 8081:80 spring-auth-frontend:latest
  ```
  Then open `http://localhost:8081`.

## Kubernetes
Apply manifests in `k8s/`:
```
kubectl apply -f k8s/postgres-secret.yaml
kubectl apply -f k8s/postgres-deployment.yaml
kubectl apply -f k8s/postgres-service.yaml
kubectl apply -f k8s/backend-deployment.yaml
kubectl apply -f k8s/backend-service.yaml
kubectl apply -f k8s/frontend-deployment.yaml
kubectl apply -f k8s/frontend-service.yaml
```
Frontend service is NodePort by default; change to LoadBalancer if your cluster supports it.

## Notes
- Passwords are stored hashed with BCrypt.
- Tests are located under `backend/src/test/java/...`
