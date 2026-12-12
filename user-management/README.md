# User Management System – Spring Boot REST API

A company-style User Management System built with **Spring Boot**. It manages employees and system users with roles, departments, and active/inactive status, and includes a simple web interface.
---

# Features

- Create, view, update, and delete users
- Each user has: name, email, phone, department, **role** (Admin / Manager / Employee) and **status** (Active / Inactive)
- Search by name, email, or department; filter by role and status in the web UI
- Validation: required fields, valid email, 10-digit mobile number, allowed roles only
- Unique email (case-insensitive) with a clear conflict error
- Centralised exception handling with clean JSON errors
- Web frontend (HTML, CSS, JavaScript) served by the same Spring Boot app
- Unit tests with JUnit 5 and Mockito (service and controller layers)

# Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Language |
| Spring Boot 4 | Backend framework |
| Spring Web MVC | REST APIs |
| Spring Data JPA + Hibernate | ORM / database access |
| MySQL | Database |
| Jakarta Bean Validation | Request validation |
| HTML, CSS, JavaScript | Frontend (fetch API) |
| JUnit 5 + Mockito | Testing |
| Maven | Build tool |

# Project Structure


user-management/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .env.example
├── .gitignore
├── README.md
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/chaitanya/usermanagement/
    │   │       ├── UserManagementApplication.java
    │   │       ├── controller/
    │   │       │   └── UserController.java
    │   │       ├── service/
    │   │       │   ├── UserService.java
    │   │       │   └── UserServiceImpl.java
    │   │       ├── repository/
    │   │       │   └── UserRepository.java
    │   │       ├── entity/
    │   │       │   ├── User.java
    │   │       │   ├── Role.java
    │   │       │   └── Status.java
    │   │       ├── dto/
    │   │       │   ├── UserRequestDTO.java
    │   │       │   ├── UserResponseDTO.java
    │   │       │   └── UserMapper.java
    │   │       └── exception/
    │   │           ├── UserNotFoundException.java
    │   │           ├── DuplicateEmailException.java
    │   │           ├── ErrorResponse.java
    │   │           └── GlobalExceptionHandler.java
    │   │
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html
    │           ├── style.css
    │           └── app.js
    │
    └── test/
        └── java/
            └── com/chaitanya/usermanagement/
                ├── service/
                │   └── UserServiceImplTest.java
                └── controller/
                    └── UserControllerTest.java


# Setup & Run

**Prerequisites:** JDK 21, MySQL (running)

1. **Database** – `user_management_db` is created automatically on first run.
2. **Configure credentials** – copy `.env.example` to `.env` and fill in your values:
   ```
   DB_URL=jdbc:mysql://localhost:3306/user_management_db?createDatabaseIfNotExist=true
   DB_USERNAME=root
   DB_PASSWORD=your_db_password
   
   `.env` is listed in `.gitignore`, so your password is never pushed to GitHub.
3. **Run the tests**
   bash
   ./mvnw test
   
4. **Start the application**
   bash
   ./mvnw spring-boot:run
   
5. Open **http://localhost:8080** for the web UI. The API is at `http://localhost:8080/api/users`.

(On Windows PowerShell use `.\mvnw.cmd` instead of `./mvnw`.)

# API Endpoints

| Method | URL | Description | Success |
|---|---|---|---|
| POST | `/api/users` | Create a user | 201 |
| GET | `/api/users` | Get all users | 200 |
| GET | `/api/users/{id}` | Get user by ID | 200 |
| GET | `/api/users/search?q=eng` | Search by name, email or department | 200 |
| PUT | `/api/users/{id}` | Update a user | 200 |
| DELETE | `/api/users/{id}` | Delete a user | 200 |

**Request body (POST / PUT)** – `status` is optional and defaults to `ACTIVE`
```json
{
  "name": "Chaitanya Deshaboina",
  "email": "chaitanya@example.com",
  "phone": "XXXXXXXXXX",
  "department": "Engineering",
  "role": "EMPLOYEE",
  "status": "ACTIVE"
}
```

**Response**
```json
{
  "id": 1,
  "name": "Chaitanya Deshaboina",
  "email": "chaitanya@example.com",
  "phone": "XXXXXXXXXX",
  "department": "Engineering",
  "role": "EMPLOYEE",
  "status": "ACTIVE"
}
```

**Validation error (400)**
```json
{
  "timestamp": "2026-12-12T15:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": {
    "email": "Email must be valid",
    "phone": "Phone must be a valid 10-digit mobile number"
  }
}
```

| Situation | Status |
|---|---|
| User not found | 404 |
| Duplicate email | 409 |
| Invalid input / unknown role / malformed JSON | 400 |
| Unexpected error | 500 |

## Quick Test (Windows PowerShell)

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/users -ContentType "application/json" -Body '{"name":"Chaitanya Deshaboina","email":"chaitanya@example.com","phone":"9876543210","department":"Engineering","role":"EMPLOYEE"}'

Invoke-RestMethod http://localhost:8080/api/users
```

## Possible Improvements

- Login and password hashing with Spring Security and JWT, with role-based access
- Pagination and sorting
- Soft delete (mark INACTIVE instead of removing the row)
- Docker setup and deployment

## License

MIT License
