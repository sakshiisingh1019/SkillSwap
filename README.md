# SkillSwap

### Peer-to-Peer Skill Exchange REST API

SkillSwap is a Spring Boot backend that enables users to share knowledge by
publishing the skills they can teach and the skills they want to learn.

The platform supports skill discovery, user matching, and structured
skill-swap requests.

---

## ✨ Key Features

- 👤 User registration and profile management
- 🎓 Skill management with `TEACH` / `LEARN`
- 🔎 Skill-based user matching
- 🤝 Skill-swap requests
- ✅ Request acceptance and rejection
- 🔐 BCrypt password hashing
- 🛡️ Centralized validation and exception handling
- 📦 DTO-based API responses
- 🗄️ MySQL persistence with Spring Data JPA

---

## 🔄 How It Works

The basic SkillSwap workflow is:

```text
User
  ↓
Add TEACH / LEARN Skills
  ↓
Find Matching Users
  ↓
Send Swap Request
  ↓
PENDING
  ↓
ACCEPTED / REJECTED
```

For example:

```text
User 1
Python → LEARN

        ↓ matching

User 3
Python → TEACH

        ↓

Potential Skill Match
        ↓
Swap Request
        ↓
PENDING → ACCEPTED / REJECTED
```
---

## 🏗️ Architecture

SkillSwap follows a layered Spring Boot architecture in which each layer has a clearly defined responsibility.

```text
                Client / Postman
                       |
                       v
              +-------------------+
              |    Controller     |
              |  REST Endpoints   |
              +-------------------+
                       |
                       v
              +-------------------+
              |     Service       |
              |  Business Logic   |
              +-------------------+
                       |
                       v
              +-------------------+
              |    Repository     |
              |   Spring Data JPA |
              +-------------------+
                       |
                       v
              +-------------------+
              |       MySQL       |
              |    Database       |
              +-------------------+
```

### Controller Layer

Handles HTTP requests and responses.
Responsibilities include:

- defining REST endpoints
- receiving request parameters and request bodies
- applying request validation
- returning appropriate HTTP status codes

### Service Layer

Contains the core business logic of the application.
Responsibilities include:

- user operations
- skill operations
- skill matching
- swap-request creation
- swap validation
- swap status management

### Repository Layer

Uses Spring Data JPA repositories to perform database operations without requiring manual SQL for standard CRUD operations.

### Entity Layer

Contains JPA entities representing the application's persistent data model.

### DTO Layer

Contains response objects used to expose only the required information through the API instead of returning complete database entities.

### Exception Layer

Contains custom exceptions and centralized exception handling for consistent API error responses.

---

## 📁 Project Structure

```text
src/
└── main/
    ├── java/
    │   └── com.skillswap/
    │       ├── controller/
    │       │   ├── UserController.java
    │       │   ├── SkillController.java
    │       │   └── SwapRequestController.java
    │       │
    │       ├── dto/
    │       │   ├── MatchResponse.java
    │       │   └── SwapRequestResponse.java
    │       │
    │       ├── entity/
    │       │   ├── User.java
    │       │   ├── Skill.java
    │       │   ├── SkillType.java
    │       │   ├── SwapRequest.java
    │       │   └── SwapStatus.java
    │       │
    │       ├── exception/
    │       │   ├── GlobalExceptionHandler.java
    │       │   ├── InvalidSwapRequestException.java
    │       │   └── ResourceNotFoundException.java
    │       │
    │       ├── repository/
    │       │   ├── UserRepository.java
    │       │   ├── SkillRepository.java
    │       │   └── SwapRequestRepository.java
    │       │
    │       └── service/
    │           ├── UserService.java
    │           ├── SkillService.java
    │           └── SwapRequestService.java
    │
    └── resources/
        └── application.properties
```

---
## 🗃️ Data Model

The core domain is built around three primary entities: `User`, `Skill`, and `SwapRequest`.

```text
                     +-------------+
                     |    User     |
                     +-------------+
                      |           |
                      |           |
                      v           v
               +----------+   +----------------+
               |   Skill  |   |  SwapRequest   |
               +----------+   +----------------+
                                  |          |
                                  |          |
                                  v          v
                              Sender       Receiver
                                |              |
                                +------User----+
```

### User

Stores information about a platform user.

Main attributes:

- `id`
- `name`
- `email`
- `password`
- `bio`

### Skill

Represents a skill associated with a user.

Main attributes:

- `id`
- `name`
- `type`
- `user`

Skill types are:

```text
TEACH
LEARN
```

### SwapRequest

Represents a request from one user to another for a specific skill.

Main attributes include:
- sender
- receiver
- skill name
- status

Supported statuses are:

```text
PENDING
ACCEPTED
REJECTED
```

### Relationships

| Relationship | Description |
|---|---|
| User → Skill | One user can have multiple skills |
| User → SwapRequest | A user can send multiple swap requests |
| User → SwapRequest | A user can receive multiple swap requests |
| SwapRequest → User | Each request has one sender and one receiver |

---
## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming language |
| Spring Boot | Application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| MySQL | Relational database |
| Maven | Dependency and build management |
| Jakarta Validation | Request validation |
| BCrypt | Password hashing |
| Postman | API testing |
| Git / GitHub | Version control and project hosting |

---
## 🧠 Core Business Logic

### TEACH / LEARN Model

Each skill is classified as either:

- `TEACH` — the user can teach this skill
- `LEARN` — the user wants to learn this skill

This classification forms the basis of the matching mechanism.

### Skill Matching

A potential match is identified when:

```text
User A → LEARN → Skill X

AND

User B → TEACH → Skill X
```

Example:

```text
User 1 → LEARN → Python
User 3 → TEACH → Python

Result:
User 3 is a potential match for User 1
```

### Swap Request Validation

Before creating a swap request, the backend verifies that the receiver actually teaches the requested skill.

```text
Receiver exists?
      |
      v
Receiver teaches requested skill?
      |
   +--+--+
   |     |
  YES    NO
   |     |
   v     v
Create   Reject
Request  Request
```

### Swap Status Workflow

A newly created request starts as:

```text
PENDING
```

It can then be updated to:
```text
ACCEPTED
```

or:
```text
REJECTED
```

---
## 🔌 API Documentation

Base URL:

```text
http://localhost:8080
```

### User APIs

| Method | Endpoint | Description | Success |
|---|---|---|---|
| POST | `/api/users/register` | Register a user | 201 Created |
| GET | `/api/users` | Get all users | 200 OK |
| GET | `/api/users/{id}` | Get user by ID | 200 OK |
| PUT | `/api/users/{id}` | Update a user | 200 OK |
| DELETE | `/api/users/{id}` | Delete a user | 204 No Content |

### Skill APIs

| Method | Endpoint | Description | Success |
|---|---|---|---|
| POST | `/api/skills/user/{userId}` | Add a skill | 200 OK |
| GET | `/api/skills` | Get all skills | 200 OK |
| GET | `/api/skills/user/{userId}` | Get user's skills | 200 OK |
| GET | `/api/skills/{id}` | Get a skill | 200 OK |
| DELETE | `/api/skills/{id}` | Delete a skill | 204 No Content |
| GET | `/api/skills/user/{userId}/matches` | Find skill matches | 200 OK |

### Swap Request APIs

| Method | Endpoint | Description | Success |
|---|---|---|---|
| POST | `/api/swaps` | Create a swap request | 201 Created |
| GET | `/api/swaps/{id}` | Get a swap request | 200 OK |
| GET | `/api/swaps/sent/{senderId}` | Get sent requests | 200 OK |
| GET | `/api/swaps/received/{receiverId}` | Get received requests | 200 OK |
| PUT | `/api/swaps/{id}/status` | Update request status | 200 OK |

---
## 🛡️ Validation & Exception Handling

The application uses Jakarta Validation and a centralized `GlobalExceptionHandler`.

### Validation Errors

Invalid input produces:

```text
400 Bad Request
```

Example:
```json
{
  "name": "Name is required",
  "email": "Enter a valid email",
  "password": "Password must be at least 6 characters"
}
```

### Resource Not Found

If a requested resource does not exist:

```text
404 Not Found
```
Example:
```json
{
  "error": "User not found with id: 999"
}
```

### Invalid Swap Request

If the receiver does not teach the requested skill:

```text
400 Bad Request
```
Example:
```json
{
  "error": "Receiver does not teach the requested skill: Java"
}
```
---
## 🔐 Security

### Password Hashing

Passwords are encoded using BCrypt before being stored in the database.

### Password Protection in Responses

Passwords are configured as write-only for JSON serialization, preventing them from being returned in standard API responses.

### Database Credentials

The database password is not stored directly in `application.properties`.

Instead:

```properties
spring.datasource.password=${DB_PASSWORD}
```

The actual password is supplied through the local environment.

> Never commit real database credentials or other secrets to GitHub.

---
## ⚙️ Configuration

The application uses MySQL.

Example configuration:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/skillswap
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}
```

The database password must be supplied locally through:

```text
DB_PASSWORD=<your-mysql-password>
```

The database itself should be created before starting the application:

```sql
CREATE DATABASE skillswap;
```
---
## 🚀 Getting Started

### Prerequisites

Make sure the following are installed:

- Java
- MySQL
- Git
- Maven or Maven Wrapper

### Clone the Repository

```bash
git clone <repository-url>
cd skillswap
```

### Create the Database

```sql
CREATE DATABASE skillswap;
```

### Configure Database Password

Set the local environment variable:

```text
DB_PASSWORD=<your-mysql-password>
```

### Run the Application

On Windows:
```bash
mvnw.cmd spring-boot:run
```

On Linux/macOS:
```bash
./mvnw spring-boot:run
```

The API will be available at:
```text
http://localhost:8080
```
---
## 🧪 Testing with Postman

The REST API has been tested using Postman.

Recommended collection structure:

```text
SkillSwap API
│
├── Users
│   ├── Register User
│   ├── Get All Users
│   ├── Get User
│   ├── Update User
│   └── Delete User
│
├── Skills
│   ├── Add Skill
│   ├── Get All Skills
│   ├── Get User Skills
│   ├── Get Skill
│   └── Delete Skill
│
├── Matching
│   └── Find Matches
│
└── Swap Requests
    ├── Create Request
    ├── Sent Requests
    ├── Received Requests
    ├── Get Request
    └── Update Status
```

The API has been manually verified for successful CRUD operations, validation errors, matching, swap creation, status updates, and invalid swap-request scenarios.

---
## ✅ Current Project Status

The core backend implementation is complete and manually verified.

### Implemented

- User CRUD
- BCrypt password hashing
- Request validation
- Global exception handling
- Skill management
- TEACH / LEARN classification
- Skill matching
- Swap request creation
- Sent and received swap requests
- Swap status updates
- DTO-based swap responses
- Swap-request business validation
- Environment-based database password configuration
- Git repository configuration
- GitHub-ready project structure

---
## ⚠️ Current Limitations

The current version focuses on the core backend workflow.

The following features are not yet implemented:

- User authentication
- JWT-based authorization
- Role-based access control
- Real-time messaging
- Notifications
- Ratings and reviews
- Advanced match ranking
- Frontend application
- Comprehensive automated test coverage

These can be added in future iterations.

---
## 🔮 Future Improvements

### Authentication & Authorization
Add Spring Security with JWT-based authentication and authorization.

### Advanced Matching
Improve matching using additional factors such as:

- proficiency level
- experience
- availability
- ratings
- learning preferences

### Request Management
Add:

- duplicate-request prevention
- stricter status transition rules
- request expiration

### Testing
Introduce comprehensive:

- unit tests
- integration tests
- controller tests
- service tests

### Frontend
Develop a dedicated frontend for:

- user profiles
- skill management
- match discovery
- swap requests
- request tracking

### Communication
Add notifications and real-time communication between matched users.

---
## 👤 Author

### Sakshi Singh

Computer Science & Engineering student and aspiring ybackend developer interested in building practical software systems using Java and Spring Boot.

**Project:** SkillSwap — Peer-to-Peer Skill Exchange REST API

**Technologies:** Java · Spring Boot · Spring Data JPA · Hibernate · MySQL · Maven · Postman

---