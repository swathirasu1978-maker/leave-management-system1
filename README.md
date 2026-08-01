# Employee Leave Management System

A Spring Boot REST API to manage employee leave requests — apply, view, approve, reject, and cancel — built with a layered architecture (Controller → Service → Repository) on top of Spring Data JPA / Hibernate.

## Tech Stack

| Layer          | Technology                          |
|----------------|--------------------------------------|
| Language       | Java 17                              |
| Framework      | Spring Boot 3.2.5                    |
| Persistence    | Spring Data JPA (Hibernate)          |
| Database       | H2 (in-memory, dev) — MySQL-ready    |
| Validation     | Jakarta Bean Validation              |
| API Docs       | springdoc-openapi (Swagger UI)       |
| Build Tool     | Maven                                |
| Boilerplate    | Lombok                               |
| Testing        | JUnit 5, Spring Boot Test            |

## Package Structure

```
com.glenwood.leave
├── LeaveManagementApplication.java   # main entry point
├── entity/            # Leave, LeaveType, LeaveStatus
├── dto/                # LeaveRequestDTO, LeaveResponseDTO, ApiResponse
├── repository/         # LeaveRepository (Spring Data JPA)
├── service/            # LeaveService (interface) + impl/LeaveServiceImpl
├── controller/         # LeaveController (REST endpoints)
├── exception/          # Custom exceptions + GlobalExceptionHandler
└── config/             # OpenApiConfig (Swagger)
```

### Architecture notes
- **Controller layer** only handles HTTP concerns (status codes, request/response mapping) — no business logic.
- **Service layer** owns all business rules (date validation, overlap detection, status transitions).
- **Repository layer** is a plain Spring Data JPA interface with one custom `@Query` for overlap detection.
- **DTOs** decouple the API contract from the JPA entity — clients can never set server-controlled fields like `leaveId`, `status`, or `appliedOn`.
- **GlobalExceptionHandler** (`@RestControllerAdvice`) centralizes error handling and maps each exception type to the correct HTTP status.

## How to Run

```bash
mvn clean install
mvn spring-boot:run
```

The app starts on **http://localhost:8080**.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:leavedb`, user: `sa`, no password)

To use MySQL instead of H2, see the commented instructions at the bottom of `src/main/resources/application.properties`.

## Database Design

**Database:** `leavedb` (H2) / `leave_management_db` (MySQL)

**Table: `leave_requests`**

| Column           | Type          | Constraints                  |
|------------------|---------------|-------------------------------|
| leave_id         | BIGINT        | PK, auto-increment            |
| employee_id      | BIGINT        | NOT NULL                      |
| employee_name    | VARCHAR(100)  | NOT NULL                      |
| leave_type       | VARCHAR(30)   | NOT NULL (enum)                |
| start_date       | DATE          | NOT NULL                      |
| end_date         | DATE          | NOT NULL                      |
| reason           | VARCHAR(500)  | NOT NULL                      |
| status           | VARCHAR(20)   | NOT NULL, default `PENDING`   |
| applied_on       | TIMESTAMP     | NOT NULL, set on create       |
| last_updated_on  | TIMESTAMP     | updated on every status change|

This assignment uses a single table since there's no separate Employee master data provided in the spec. `employee_id` is treated as an external reference (validated for a positive numeric value); it is not a foreign key.

## API Documentation

Base URL: `http://localhost:8080/api/leaves`

All responses are wrapped in a uniform envelope:
```json
{
  "success": true,
  "message": "...",
  "data": { },
  "timestamp": "2026-08-01 10:00:00"
}
```

### 1. Apply for Leave
- **POST** `/api/leaves`
- **Request Body:**
```json
{
  "employeeId": 101,
  "employeeName": "Arun Kumar",
  "leaveType": "CASUAL_LEAVE",
  "startDate": "2026-08-10",
  "endDate": "2026-08-12",
  "reason": "Family function"
}
```
- **Sample Response (201 Created):**
```json
{
  "success": true,
  "message": "Leave request submitted successfully.",
  "data": {
    "leaveId": 1,
    "employeeId": 101,
    "employeeName": "Arun Kumar",
    "leaveType": "CASUAL_LEAVE",
    "startDate": "2026-08-10",
    "endDate": "2026-08-12",
    "reason": "Family function",
    "status": "PENDING",
    "appliedOn": "2026-08-01 10:00:00",
    "lastUpdatedOn": "2026-08-01 10:00:00"
  },
  "timestamp": "2026-08-01 10:00:00"
}
```
- **Expected Status:** `201 Created` (success) / `400 Bad Request` (validation or start>end) / `409 Conflict` (overlap)

### 2. View All Leave Requests
- **GET** `/api/leaves`
- **Expected Status:** `200 OK`

### 3. View Leave by ID
- **GET** `/api/leaves/{leaveId}`
- **Expected Status:** `200 OK` / `404 Not Found`

### 4. View Leaves for an Employee
- **GET** `/api/leaves/employee/{employeeId}`
- **Expected Status:** `200 OK` (empty array if none) / `400 Bad Request` (invalid employeeId, e.g. 0 or negative)

### 5. Approve a Leave
- **PUT** `/api/leaves/{leaveId}/approve`
- **Expected Status:** `200 OK` / `404 Not Found` / `400 Bad Request` (already approved/rejected/cancelled)

### 6. Reject a Leave
- **PUT** `/api/leaves/{leaveId}/reject`
- **Expected Status:** `200 OK` / `404 Not Found` / `400 Bad Request` (already rejected/approved/cancelled)

### 7. Cancel a Leave
- **PUT** `/api/leaves/{leaveId}/cancel`
- **Expected Status:** `200 OK` / `404 Not Found` / `400 Bad Request` (not in PENDING state)

## Business Rules Implemented

| Rule | Where enforced |
|---|---|
| Start date cannot be after end date | `LeaveServiceImpl.applyForLeave()` |
| No overlapping leave for the same employee | `LeaveRepository.findOverlappingLeaves()` + service check |
| Cannot approve an already approved leave | `LeaveServiceImpl.approveLeave()` |
| Cannot reject an already rejected leave | `LeaveServiceImpl.rejectLeave()` |
| Cancelled leave cannot be approved | Guarded in `approveLeave()` (status check) |
| Invalid employee IDs handled | `employeeId` bean-validated as `@Positive`; also checked in `getLeavesByEmployeeId()` |
| Mandatory field validation | Jakarta Bean Validation annotations on `LeaveRequestDTO` |

## Test Cases Covered

See `src/test/java/com/glenwood/leave/LeaveServiceTest.java` for automated JUnit tests, and the submission Word document for the full manual test case table (Postman-executed), covering:
- Positive cases (valid apply / approve / reject / cancel)
- Negative cases (start > end, duplicate/overlapping leave, invalid state transitions)
- Boundary cases (employeeId = 0, single-day leave where start == end)
- Validation cases (missing mandatory fields)
- Exception handling (non-existent leaveId, malformed JSON)

## Postman Collection

A ready-to-import Postman collection is included at `postman/Leave-Management-System.postman_collection.json`.

## Author
Prepared as part of the Glenwood Systems Java Backend Developer Assessment.
