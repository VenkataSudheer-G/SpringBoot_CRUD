# SpringBoot CRUD

A Spring Boot REST API for managing employee records with create, read, update, delete, search, pagination, validation, OpenAPI docs, and test coverage.

## 1. Project Overview

This project is a backend service built with Spring Boot. It exposes REST endpoints to manage employees and stores data using JPA.

Features included:

- Create employee
- Get employee by id
- List employees with pagination
- Search employees by name or department
- Update employee
- Delete employee
- Input validation
- Structured error responses
- Swagger UI / OpenAPI documentation
- Controller and service tests

## 2. Tech Stack

- Java 17
- Spring Boot 4
- Spring Web MVC
- Spring Data JPA
- H2 Database
- MySQL Driver
- Maven
- Lombok
- Swagger / OpenAPI via springdoc
- JUnit 5 and Mockito

## 3. Project Structure

```text
src/
  main/
    java/com/codechaistudio/employee_service/
      config/
      controller/
      dto/
      entity/
      exception/
      mapper/
      repository/
      service/
    resources/
      application.properties
  test/
    java/com/codechaistudio/employee_service/
      controller/
      service/
    resources/
      application.properties
```

## 4. How The Project Works

The request flow is:

1. Client sends an HTTP request to `/employees`
2. `EmployeeController` receives the request
3. `EmployeeServiceImpl` processes business logic
4. `EmployeeRepository` talks to the database
5. `EmployeeMapper` converts entity objects to response DTOs
6. JSON response is returned to the client

## 5. Main Components

### `EmployeeController`

Handles REST endpoints.

Examples:

- `POST /employees`
- `GET /employees`
- `GET /employees/{id}`
- `PUT /employees/{id}`
- `DELETE /employees/{id}`

### `EmployeeService` and `EmployeeServiceImpl`

Contains business logic:

- employee creation
- employee lookup
- update and delete logic
- pagination and search validation
- transaction boundaries

### `EmployeeRepository`

Extends `JpaRepository<Employee, Long>` and provides:

- built-in CRUD methods
- custom search query for `name` and `department`

### `EmployeeMapper`

Converts:

- `EmployeeRequest` -> `Employee`
- `Employee` -> `EmployeeResponse`

### DTOs

- `EmployeeRequest`: input payload
- `EmployeeResponse`: output payload
- `PagedEmployeeResponse`: paginated response wrapper
- `ApiErrorResponse`: standard error response

### Exception Handling

Global exception handling is implemented using `@RestControllerAdvice`.

It handles:

- invalid request input
- validation failures
- employee not found cases

## 6. Database Configuration

By default, this project starts with an in-memory H2 database.

Default application properties:

```properties
spring.datasource.url=${DB_URL:jdbc:h2:mem:employee_db;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE}
spring.datasource.username=${DB_USERNAME:sa}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.driver-class-name=${DB_DRIVER:org.h2.Driver}
spring.jpa.properties.hibernate.dialect=${HIBERNATE_DIALECT:org.hibernate.dialect.H2Dialect}
```

That means:

- if you do nothing, the project runs with H2
- if you provide MySQL environment variables, the project can run with MySQL instead

## 7. Step-by-Step Setup and Run

### Option A: Run With Default H2 Database

This is the easiest option.

#### Step 1: Install prerequisites

Make sure you have:

- Java 17
- Maven, or use the included Maven wrapper

Check Java:

```powershell
java -version
```

#### Step 2: Open the project folder

```powershell
cd C:\Users\venka\Downloads\employee-service\employee-service
```

#### Step 3: Run the application

Using Maven wrapper on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

#### Step 4: Verify the app is running

Open:

- `http://localhost:8080/swagger-ui.html`
- `http://localhost:8080/v3/api-docs`

#### Step 5: Test the API

Example:

```powershell
Invoke-RestMethod -Method Get -Uri "http://localhost:8080/employees"
```

### Option B: Run With MySQL

Use this if you want persistent database storage.

#### Step 1: Create a MySQL database

Example:

```sql
CREATE DATABASE employee_db;
```

#### Step 2: Set environment variables

Example PowerShell session:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/employee_db"
$env:DB_DRIVER="com.mysql.cj.jdbc.Driver"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_password"
$env:HIBERNATE_DIALECT="org.hibernate.dialect.MySQLDialect"
```

#### Step 3: Start the application

```powershell
.\mvnw.cmd spring-boot:run
```

## 8. Build The Project

Compile:

```powershell
.\mvnw.cmd clean compile
```

Create jar:

```powershell
.\mvnw.cmd clean package
```

Run tests:

```powershell
.\mvnw.cmd test
```

Run packaged jar:

```powershell
java -jar target\employee-service-0.0.1-SNAPSHOT.jar
```

## 9. API Endpoints

Base URL:

```text
http://localhost:8080
```

### Create Employee

`POST /employees`

Request body:

```json
{
  "name": "Alice",
  "department": "HR"
}
```

Response:

```json
{
  "id": 1,
  "name": "Alice",
  "department": "HR"
}
```

### Get All Employees

`GET /employees`

Supported query parameters:

- `search`
- `page`
- `size`
- `sortBy`
- `sortDir`

Example:

```text
GET /employees?page=0&size=5&sortBy=name&sortDir=ASC
```

Example response:

```json
{
  "content": [
    {
      "id": 1,
      "name": "Alice",
      "department": "HR"
    }
  ],
  "page": 0,
  "size": 5,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true,
  "empty": false,
  "sortBy": "name",
  "sortDirection": "ASC"
}
```

### Search Employees

Searches in both `name` and `department`.

```text
GET /employees?search=engine
```

### Get Employee By Id

`GET /employees/{id}`

Example:

```text
GET /employees/1
```

### Update Employee

`PUT /employees/{id}`

Request body:

```json
{
  "name": "Robert",
  "department": "Operations"
}
```

### Delete Employee

`DELETE /employees/{id}`

Response:

- HTTP `204 No Content`

## 10. Validation Rules

For `EmployeeRequest`:

- `name` is required
- `department` is required
- both fields must be 100 characters or less

For list endpoints:

- `page` must be `0` or greater
- `size` must be greater than `0`
- `size` must be less than or equal to `100`
- `sortBy` must be one of `id`, `name`, `department`
- `sortDir` must be `ASC` or `DESC`

## 11. Error Response Format

Example validation error:

```json
{
  "timestamp": "2026-04-24T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/employees",
  "validationErrors": {
    "name": "Name is required",
    "department": "Department is required"
  }
}
```

Example not found error:

```json
{
  "timestamp": "2026-04-24T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Employee with id 9999 not found",
  "path": "/employees/9999",
  "validationErrors": null
}
```

## 12. Swagger / OpenAPI

After starting the app, open:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Swagger UI helps you:

- inspect endpoints
- send requests from the browser
- view request/response models

## 13. Testing

This project includes:

- controller integration tests using `MockMvc`
- service unit tests using `Mockito`

Run tests:

```powershell
.\mvnw.cmd test
```

## 14. Git Commands Used For GitHub Push

If you want to push future changes:

```powershell
git add .
git commit -m "Update README"
git push
```

## 15. Future Improvements

Possible next upgrades:

- add `PATCH` endpoint
- add department filter endpoint
- add Docker support
- add profiles for `dev`, `test`, and `prod`
- add authentication and authorization
- add audit fields like `createdAt` and `updatedAt`

## 16. Author

GitHub: `VenkataSudheer-G`
