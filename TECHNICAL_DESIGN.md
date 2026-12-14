
# Candidate Management System - Technical Design Document

## 1. Objective

The objective of this application is to provide a backend system for managing candidate information.

The application supports candidate creation, retrieval, modification, deletion, searching and filtering through REST APIs.

The solution focuses on maintainability, data consistency, error handling, automated testing and future scalability.

## 2. Technology Selection

### Java 21

Java provides object-oriented programming, strong type checking, exception handling and a mature development ecosystem.

### Spring Boot

Spring Boot simplifies backend application development through automatic configuration, dependency injection and an embedded web server.

### PostgreSQL

PostgreSQL was selected because candidate information is structured and requires reliable persistence, data consistency and database constraints.

### Spring Data JPA and Hibernate

These technologies simplify database operations and object-relational mapping, reducing the need to write repetitive SQL queries.

### Maven

Maven manages project dependencies, compilation, automated testing and application packaging.

### JUnit and Mockito

JUnit is used for automated testing, while Mockito isolates dependencies to test business logic independently.

## 3. Application Architecture

The application follows a layered monolithic architecture.

```text
Client / Postman
       |
       v
Controller Layer
       |
       v
Service Layer
       |
       v
Repository Layer
       |
       v
PostgreSQL Database
```

A layered monolithic architecture was selected instead of microservices because the current application has a limited business scope.

This approach reduces deployment complexity and makes development, debugging and testing easier.

## 4. Package Structure

```text
com.example.candidate_management
|
|-- controller
|-- dto
|-- entity
|-- exception
|-- repository
|-- service
|-- CandidateManagementApplication.java
```

### Controller Layer

Receives HTTP requests, validates request data and returns HTTP responses.

### Service Layer

Implements business logic, duplicate email checks, candidate management operations and search validations.

### Repository Layer

Communicates with PostgreSQL using Spring Data JPA.

### Entity Layer

Defines the database representation of candidate information.

### DTO Layer

Separates API request and response objects from database entities.

### Exception Layer

Handles application exceptions and provides meaningful error responses.

## 5. Database Design

Database name: candidate_db

Table name: candidates

| Field | Data Type | Purpose |
|---|---|---|
| id | BIGINT | Primary key |
| name | VARCHAR | Candidate name |
| email | VARCHAR | Unique email address |
| phone | VARCHAR | Contact number |
| skills | VARCHAR | Candidate skills |
| experience | INTEGER | Years of experience |
| location | VARCHAR | Candidate location |
| status | VARCHAR | Candidate status |

### Design Decisions

- A generated primary key uniquely identifies each candidate.
- Email uniqueness helps prevent duplicate candidate records.
- Phone numbers are stored as strings because they are identifiers rather than numerical values.
- Experience is stored as an integer to support range-based filtering.
- Candidate skills are stored as text to keep the initial implementation simple.

A separate skills table with candidate-to-skill relationships can be introduced when advanced skill-based searching becomes necessary.

## 6. API Design

The application exposes RESTful APIs using standard HTTP methods.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/candidates | Create candidate |
| GET | /api/candidates | Retrieve candidates |
| GET | /api/candidates/{id} | Retrieve candidate by ID |
| PUT | /api/candidates/{id} | Update candidate |
| DELETE | /api/candidates/{id} | Delete candidate |
| GET | /api/candidates/search | Search and filter candidates |

JSON is used for request and response data.

## 7. Candidate Creation Flow

1. The client sends a POST request containing candidate information.
2. The controller receives the request.
3. Input validation is performed.
4. The service checks whether the email already exists.
5. If the email exists, a duplicate email exception is raised.
6. Otherwise, candidate information is saved through the repository.
7. PostgreSQL persists the candidate record.
8. The application returns the candidate response.

## 8. Search and Filtering

The application supports searching and filtering candidates using criteria such as:

- Candidate name
- Skills
- Location
- Minimum experience
- Maximum experience
- Candidate status

Multiple criteria can be used to narrow down search results.

Invalid experience ranges and unsupported status values are handled through validation.

## 9. Pagination and Sorting

Pagination limits the number of candidate records returned in a single response.

Spring Data Pageable and PageRequest are used to support paginated results.

Benefits include:

- Reduced response payload size
- Lower application memory consumption
- Improved usability for large candidate lists
- Reduced unnecessary data retrieval

Sorting allows candidate records to be returned in a requested order.

## 10. Validation and Error Handling

The application uses request validation and custom exceptions to handle invalid operations.

Examples include:

- Invalid candidate information
- Duplicate email addresses
- Candidate ID not found
- Invalid experience ranges
- Invalid candidate status

Standard HTTP status codes communicate the outcome of API requests.

| Status Code | Meaning |
|---|---|
| 200 | Successful request |
| 201 | Resource created |
| 204 | Successful deletion |
| 400 | Invalid request |
| 404 | Resource not found |
| 409 | Resource conflict |
| 500 | Unexpected server error |

Centralized exception handling improves consistency and maintainability.

## 11. Security Considerations

The current implementation includes:

- Database credentials supplied through environment variables.
- Request data validation.
- Database constraints to maintain data integrity.
- Local-only application access through the loopback address.

The application is intended for local demonstration and is not production-ready.

Before production deployment, the following should be introduced:

- Authentication and authorization
- Role-based access control
- HTTPS encryption
- Secure secrets management
- Restricted database user permissions
- Protection of candidate personal information
- API rate limiting
- Audit logging

## 12. Logging and Monitoring

Spring Boot and Hibernate logs are used during development to monitor application startup, database connectivity and application errors.

SQL logging is enabled for local debugging.

For production environments, SQL logging should be reviewed or disabled to reduce overhead and avoid exposing sensitive information.

Future improvements include:

- Structured application logging
- Request correlation IDs
- Centralized log management
- Application health monitoring
- Performance metrics and alerts

## 13. Testing Strategy

### Unit Testing

JUnit and Mockito are used to test service-layer business logic independently of the database.

Test scenarios include:

- Successful candidate creation
- Duplicate email handling
- Candidate retrieval
- Candidate update
- Candidate deletion
- Candidate not found
- Empty candidate lists
- Invalid experience ranges
- Invalid status filters

### Controller Testing

MockMvc is used to verify controller behavior, HTTP response codes and JSON responses.

### Manual API Testing

Postman is used to execute REST API requests against the running application.

### Build Verification

The Maven clean install command was executed successfully, generating an executable JAR file.

Dedicated database integration testing and performance testing are identified as future improvements.

## 14. Current Performance Considerations

The application uses pagination to limit the number of records returned by list APIs.

Spring Data JPA simplifies database access, while HikariCP manages database connections through connection pooling.

Primary key and unique email constraints provide indexed access for corresponding database operations.

The current implementation has been functionally tested locally. Large-scale performance benchmarks have not been performed.

## 15. Scalability and Future Growth

If the application grows significantly in terms of users and candidate records, the following improvements can be introduced.

### 15.1 Database Indexing

Additional indexes can be introduced for frequently searched fields such as location, status and experience.

Index selection should be based on actual query patterns and PostgreSQL execution plans.

### 15.2 Query Optimization

Slow queries can be identified using PostgreSQL EXPLAIN ANALYZE.

Query optimization and appropriate data selection can reduce database response times.

For large datasets, keyset pagination can be considered instead of deep offset-based pagination.

### 15.3 Improved Skills Data Model

Candidate skills can be moved into a separate relational table.

This would improve data consistency and support more accurate skill-based filtering.

### 15.4 Caching

Redis can be introduced to cache frequently accessed data where appropriate.

Cache invalidation must be handled when candidate records are updated or deleted.

### 15.5 Horizontal Scaling

Multiple instances of the Spring Boot application can be deployed behind a load balancer.

This would distribute incoming requests and improve application availability.

### 15.6 Database Scaling

Database performance can be improved through:

- Connection pool tuning
- Read replicas for read-heavy workloads
- Database partitioning where justified
- Automated backups
- Database monitoring

### 15.7 Advanced Search

PostgreSQL full-text search or trigram indexes can improve text-based searching.

A dedicated search engine such as Elasticsearch can be considered if search complexity and data volume increase substantially.

### 15.8 Asynchronous Processing

Message queues such as Kafka or RabbitMQ can be introduced for future background operations, including bulk candidate imports and notifications.

### 15.9 Containerization and Deployment

Docker can be used to package the application and its dependencies.

CI/CD pipelines can automate building, testing and deployment.

Kubernetes can be considered when multiple application instances require orchestration.

### 15.10 Proposed Scalable Architecture

```text
                Clients
                   |
              Load Balancer
                   |
       -------------------------
       |           |           |
   Spring Boot Spring Boot Spring Boot
   Instance 1  Instance 2  Instance 3
       |           |           |
       -------------------------
                   |
            PostgreSQL Primary
                   |
             Read Replicas

   Optional Supporting Components:
   - Redis Cache
   - Search Engine
   - Message Queue
   - Monitoring and Logging
```

These components are proposed future enhancements and are not part of the current implementation.

Scaling decisions should be based on measured performance, traffic patterns and actual business requirements.

## 16. Current Limitations

- The application is designed for local execution.
- No dedicated graphical frontend is implemented.
- Authentication and authorization are not implemented.
- Skills are stored as text.
- Database schema management uses Hibernate auto-update.
- Dedicated integration and load testing are not included.
- Distributed deployment is not implemented.

For production use, database migrations using Flyway or Liquibase should replace automatic schema updates.

## 17. Engineering Trade-offs

A layered monolithic architecture was selected to avoid unnecessary complexity.

PostgreSQL was selected instead of a NoSQL database because candidate information is structured and benefits from relational constraints.

A simple skills field was selected to reduce initial development complexity, with normalization planned as a future improvement.

Pagination was introduced to improve data retrieval efficiency.

Advanced infrastructure components were not implemented because they are unnecessary for the current application scope.

## 18. Conclusion

The Candidate Management System demonstrates Java backend development, REST API design, relational database modelling, layered architecture, input validation, exception handling and automated testing.

The current implementation provides a functional foundation that can be extended to support larger datasets, additional users, improved security and production deployment.
