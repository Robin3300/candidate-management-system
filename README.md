
# Candidate Management System

## 1. Project Overview

The Candidate Management System is a REST API-based backend application developed using Java, Spring Boot and PostgreSQL.

The application helps recruitment teams manage candidate information, perform search operations and filter candidates based on different criteria.

## 2. Features

- Create new candidates
- View all candidates
- View candidate details by ID
- Update existing candidate information
- Delete candidates
- Search candidates
- Filter candidates using multiple criteria
- Pagination and sorting
- Input validation
- Duplicate email prevention
- Exception handling
- Persistent database storage
- Automated testing

## 3. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| PostgreSQL | Relational database |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| Mockito | Mocking dependencies |
| MockMvc | Controller testing |
| Postman | Manual API testing |
| IntelliJ IDEA | Development environment |

## 4. Application Architecture

The application follows a layered architecture.

Client (Postman)
|
Controller Layer
|
Service Layer
|
Repository Layer
|
PostgreSQL Database

### Controller Layer

Handles incoming HTTP requests and returns appropriate responses.

### Service Layer

Contains business logic, candidate management operations and business validations.

### Repository Layer

Handles database operations using Spring Data JPA.

### Entity Layer

Represents the candidate database table.

### DTO Layer

Handles request and response data transfer.

### Exception Layer

Handles application errors and returns appropriate error responses.

## 5. Prerequisites

Before running the application, install:

- Java JDK 21
- PostgreSQL
- Git
- Postman (optional)
- IntelliJ IDEA (optional)

The Maven Wrapper is included in the project.

## 6. Database Setup

Open pgAdmin or PostgreSQL and create a database:

```sql
CREATE DATABASE candidate_db;
```

Database configuration:

- Host: localhost
- Port: 5432
- Database: candidate_db
- Username: postgres

The database password is supplied through an environment variable named DB_PASSWORD.

The application uses Hibernate to manage the database table structure.

## 7. Application Configuration

The configuration file is located at:

src/main/resources/application.properties

```properties
spring.application.name=candidate-management

spring.datasource.url=jdbc:postgresql://localhost:5432/candidate_db
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

server.port=8081
server.address=127.0.0.1
```

Database credentials should not be committed to Git.

## 8. Build the Application

Open PowerShell in the project root directory.

Set the PostgreSQL password:

```powershell
$env:DB_PASSWORD="YOUR_POSTGRESQL_PASSWORD"
```

Build the application:

```powershell
.\mvnw.cmd clean install
```

After a successful build, the executable JAR file will be generated inside the target directory.

## 9. Run the Application

Ensure PostgreSQL is running.

Run the following command from the project root:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, run the generated JAR file:

```powershell
java -jar target/candidate-management-0.0.1-SNAPSHOT.jar
```

The application will be available at:

http://localhost:8081

## 10. REST API Endpoints

Base URL:

http://localhost:8081/api/candidates

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | /api/candidates | Create candidate |
| GET | /api/candidates | Get all candidates |
| GET | /api/candidates/{id} | Get candidate by ID |
| PUT | /api/candidates/{id} | Update candidate |
| DELETE | /api/candidates/{id} | Delete candidate |
| GET | /api/candidates/search | Search and filter candidates |

## 11. Sample Create Candidate Request

Method: POST

URL: http://localhost:8081/api/candidates

Content-Type: application/json

```json
{
  "name": "Rahul Sharma",
  "email": "rahul@example.com",
  "phone": "9876543210",
  "skills": "Java, Spring Boot, SQL",
  "experience": 3,
  "location": "Gurgaon",
  "status": "ACTIVE"
}
```

## 12. Pagination

Example:

http://localhost:8081/api/candidates?page=0&size=10

Pagination helps limit the number of records returned in a single API response.

## 13. Error Handling

The application handles common error scenarios using appropriate HTTP status codes.

| Status Code | Description |
|---|---|
| 200 | Successful request |
| 201 | Candidate created |
| 204 | Candidate deleted |
| 400 | Invalid request |
| 404 | Candidate not found |
| 409 | Duplicate email |
| 500 | Internal server error |

## 14. Automated Testing

Automated tests are implemented using JUnit, Mockito and MockMvc.

Test coverage includes:

- Candidate creation
- Duplicate email handling
- Candidate retrieval
- Candidate update
- Candidate deletion
- Candidate not found scenarios
- Empty candidate list
- Invalid experience range
- Invalid status filter
- Controller API responses

Run automated tests using:

```powershell
.\mvnw.cmd test
```

Test reports are generated inside:

target/surefire-reports

## 15. Postman Collection

The Postman collection is included in the project:

Candidate-Management.postman_collection.json

Import this file into Postman to execute and verify the REST APIs.

## 16. Security Considerations

- Database password is managed through an environment variable.
- Request data is validated.
- Duplicate candidate emails are prevented.
- Application errors are handled centrally.
- The application is configured for local access.

Authentication and authorization can be introduced before production deployment.

## 17. Future Enhancements

- JWT-based authentication
- Role-based access control
- Database indexing and query optimization
- Redis caching
- Advanced candidate search
- Docker-based deployment
- CI/CD pipeline
- Application monitoring and centralized logging
- Additional integration and performance testing

## 18. Conclusion

The Candidate Management System demonstrates Java backend development, REST API design, database persistence, layered architecture, error handling and automated testing.

The application is designed to be maintainable and extensible for future requirements.
