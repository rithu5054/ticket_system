# Beginner Learning Notes: Architecture, Core Concepts & Request Flows

> **Targeted for**: Final-year CSE Student preparing for Java Backend Interviews (6 LPA benchmark).  
> **Approach**: Simple, jargon-free explanations, real code references from this project, and interview explanations.

---

## Table of Contents
1. [Backend Layered Architecture (Controller -> Service -> Repository)](#1-backend-layered-architecture)
2. [Entities vs. DTOs: Why We Never Expose Entities](#2-entities-vs-dtos)
3. [Dependency Injection & Inversion of Control (IoC)](#3-dependency-injection--inversion-of-control)
4. [JPA, Hibernate, and JpaRepository](#4-jpa-hibernate-and-jparepository)
5. [Database: MySQL vs. In-Memory H2](#5-database-mysql-vs-in-memory-h2)
6. [Spring Security & JWT Authentication Flow](#6-spring-security--jwt-authentication-flow)
7. [Password Hashing with BCrypt](#7-password-hashing-with-bcrypt)
8. [Role-Based Access Control (RBAC)](#8-role-based-access-control-rbac)
9. [Bean Validation & Centralized Exception Handling](#9-bean-validation--centralized-exception-handling)
10. [AI Integration & The Human-in-the-Loop Philosophy](#10-ai-integration--the-human-in-the-loop-philosophy)
11. [How React Communicates with Spring Boot (Axios & CORS)](#11-how-react-communicates-with-spring-boot)
12. [Step-by-Step Walkthrough of a Real Request](#12-step-by-step-walkthrough-of-a-real-request)

---

## 1. Backend Layered Architecture

In modern backend development, code is divided into separate layers where each layer has **one single responsibility**.

```
[HTTP Request] ---> Controller Layer ---> Service Layer ---> Repository Layer ---> Database
```

### Layer Breakdown:

| Layer | What It Does | Why We Need It | File Example in Project |
|---|---|---|---|
| **Controller** | Receives HTTP requests, validates incoming JSON, delegates to Service, and returns HTTP status codes. | Keeps HTTP handling separated from business logic. Prevents messy code. | `TicketController.java` |
| **Service** | Contains the core business logic (e.g. checking ticket permissions, calculating statistics, calling AI). | Reusable business rules; independent of HTTP or database specifics. | `TicketService.java` |
| **Repository** | Communicates directly with the database using SQL queries or Spring Data methods. | Abstracts database operations away from business logic. | `TicketRepository.java` |

> **Interview Golden Rule:** "Controllers handle HTTP protocols; Services handle business rules; Repositories handle database transactions."

---

## 2. Entities vs. DTOs

### What is an Entity?
An **Entity** (`User.java`, `Ticket.java`) is a Java class that maps 1-to-1 to a database table row using JPA annotations (`@Entity`, `@Table`, `@Id`).

### What is a DTO (Data Transfer Object)?
A **DTO** (`RegisterRequest.java`, `TicketResponseDto.java`) is a plain Java object used only to transfer data between the client (React) and the server (Spring Boot).

### Why do we NEVER return Entities directly from Controllers?
1. **Security (Information Hiding)**: The `User` entity contains `password` (hashed). If we return the entity directly, the password hash is serialized into JSON and sent to the browser! By using `UserSummaryDto`, we only include `id`, `name`, and `email`.
2. **Infinite Recursion / Circular Dependency**: In JPA, a `Ticket` references a `Customer`, and a `Customer` could reference a list of `Tickets`. When Jackson serializes this to JSON, it causes an infinite loop (`StackOverflowError`).
3. **Decoupling**: If you rename a database column in the entity, you don't break the external mobile app or web frontend API contract.

---

## 3. Dependency Injection & Inversion of Control (IoC)

### What is Inversion of Control (IoC)?
Normally, in Java, when class A needs class B, you do:
```java
TicketService service = new TicketService(); // BAD: tightly coupled!
```
In Spring Boot, the Spring Framework creates and manages objects (called **Beans**) in the ApplicationContext container. **You don't instantiate classes yourself; Spring creates and injects them for you.**

### Why Constructor Injection?
In this project, we use **Constructor-Based Dependency Injection**:
```java
@Service
public class TicketService {
    private final TicketRepository ticketRepository;

    // Spring Boot automatically injects TicketRepository when creating TicketService
    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }
}
```
* **Why it's preferred over `@Autowired` on fields**:
  1. Fields can be declared `final`, ensuring immutability.
  2. Makes unit testing trivial: you can instantiate `new TicketService(mockRepo)` in JUnit without needing to start a heavy Spring container.
  3. Prevents hidden null pointer errors.

---

## 4. JPA, Hibernate, and JpaRepository

### The Difference in One Sentence:
* **JPA (Jakarta Persistence API)** is the *specification / interface* (the rules).
* **Hibernate** is the *implementation* (the engine that generates SQL queries).
* **Spring Data JPA** is the *convenience layer* that eliminates boilerplate code by providing `JpaRepository`.

### How `JpaRepository` Works:
When you declare:
```java
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByCustomerId(Long customerId);
}
```
You don't write any SQL! Spring Data JPA inspects the method name `findByCustomerId` at startup and automatically generates the prepared SQL query:
```sql
SELECT * FROM tickets WHERE customer_id = ?;
```

---

## 5. Database: MySQL vs. In-Memory H2

* **MySQL**: A persistent, relational database management system (RDBMS) that stores data on physical disk. We use it for production data integrity and ACID transactions.
* **H2**: An ultra-fast, in-memory Java database. It requires zero installation and is embedded inside the Spring Boot process. In this project, we provide `application-h2.properties` so anyone reviewing the project can run it instantly without configuring MySQL.

---

## 6. Spring Security & JWT Authentication Flow

### What is JWT (JSON Web Token)?
A JWT is a compact, URL-safe string consisting of three parts separated by dots (`.`):
```
[Header].[Payload].[Signature]
```
1. **Header**: Algorithm and token type (`{"alg": "HS256", "typ": "JWT"}`).
2. **Payload**: User claims (`{"sub": "alex@example.com", "role": "ROLE_CUSTOMER", "exp": 1757512800}`).
3. **Signature**: Cryptographic hash created using our server secret key (`JWT_SECRET`).

### Complete Authentication Flow:
```
1. User enters email & password on React login form.
2. React sends POST /api/auth/login to Spring Boot.
3. AuthService passes credentials to AuthenticationManager.
4. CustomUserDetailsService loads user from MySQL database.
5. PasswordEncoder verifies BCrypt hash matches entered password.
6. JwtUtils generates a signed JWT token containing email & role.
7. Backend returns JSON: { "token": "eyJhbGciOi...", "name": "Alex", ... }
8. React receives token and stores it in localStorage.
9. For all subsequent requests, Axios automatically includes:
   Authorization: Bearer eyJhbGciOi...
10. JwtAuthenticationFilter intercepts the request, validates the signature,
    and sets the authenticated user in Spring's SecurityContextHolder.
```

---

## 7. Password Hashing with BCrypt

### Why we NEVER store plain text passwords:
If an unauthorized person accesses the database, plain text passwords reveal all user credentials.

### How BCrypt works (`BCryptPasswordEncoder`):
* BCrypt includes a **Salt** (a random sequence added before hashing).
* Even if two users have the password `"Password123"`, their BCrypt hashes are completely different:
  * User A: `$2a$10$e8wF3Qvj1...`
  * User B: `$2a$10$z7xR8Kp99...`
* BCrypt uses a configurable **work factor** (cost) that intentionally slows down brute-force and dictionary attacks.

---

## 8. Role-Based Access Control (RBAC)

We implement 3 distinct roles in `Role.java`:
1. `ROLE_CUSTOMER`: Can create tickets, view *only their own* tickets, and reply to messages.
2. `ROLE_AGENT`: Can view all tickets in the system, search/filter, run AI analysis, edit suggestions, and resolve tickets.
3. `ROLE_ADMIN`: Can inspect system analytics and modify user roles.

### How it is enforced:
* In `SecurityConfig.java`:
  ```java
  .requestMatchers("/api/admin/**").hasRole("ADMIN")
  .requestMatchers("/api/tickets/*/analyze").hasAnyRole("AGENT", "ADMIN")
  ```
* In Service Layer (`TicketService.java`):
  ```java
  if (currentUser.getRole() == Role.ROLE_CUSTOMER &&
      !ticket.getCustomer().getId().equals(currentUser.getId())) {
      throw new UnauthorizedException("You cannot view another customer's ticket.");
  }
  ```
  *(This prevents Horizontal Privilege Escalation!)*

---

## 9. Bean Validation & Centralized Exception Handling

### Bean Validation:
Instead of manual `if (title == null || title.length() < 5)` checks inside controllers, we annotate DTOs:
```java
@NotBlank(message = "Ticket title is required")
@Size(min = 5, max = 200, message = "Title must be between 5 and 200 characters")
private String title;
```
Adding `@Valid` in the controller triggers automatic validation.

### Centralized Exception Handling (`GlobalExceptionHandler.java`):
When an exception occurs anywhere in the application, `@RestControllerAdvice` catches it and converts it into a clean JSON response:
```json
{
  "status": 404,
  "message": "Ticket not found with id: '99'",
  "timestamp": "2026-09-10T10:15:00"
}
```
* **Why this is critical for placements**: Leaking Java stack traces (`NullPointerException at com...`) to the client is a serious security vulnerability (Information Disclosure).

---

## 10. AI Integration & The Human-in-the-Loop Philosophy

### Why Human-in-the-Loop?
Autonomous LLMs in customer service can hallucinate promises (e.g. *"We will give you $500 credit"*). Our system uses AI as an **assistant for the agent**, not an automated responder.

### Resilience & Graceful Fallback:
1. When configured with `LLM_API_KEY`, `LLMClientService` sends an HTTP POST request with a strict JSON system prompt.
2. If the API key is missing, network fails, or rate limits occur:
   * The system catches the error.
   * Calls `MockAIService` (intelligent rule-based NLP).
   * Appends an informational note to the summary.
   * **The ticket system continues running without disruption.**

---

## 11. How React Communicates with Spring Boot

1. **Base URL & Proxy**: In `vite.config.js`, any request to `/api/*` is proxied to `http://localhost:8080/api/*`.
2. **Axios Request Interceptor**: Every time React makes an API call, Axios attaches:
   ```javascript
   config.headers.Authorization = `Bearer ${localStorage.getItem('token')}`;
   ```
3. **CORS (Cross-Origin Resource Sharing)**: In `SecurityConfig.java`, we configure `CorsConfigurationSource` to allow origins `http://localhost:5173`. Without this, the browser blocks requests due to Same-Origin Policy.

---

## 12. Step-by-Step Walkthrough of a Real Request

### Scenario: Customer submits "Charged twice for subscription"

```
Step 1 [React Frontend]:
   Customer enters title and description, clicks "Submit Ticket".
   Axios makes HTTP POST to /api/tickets with JSON body and JWT in header.

Step 2 [JwtAuthenticationFilter]:
   Filter intercepts request, extracts Bearer token, verifies HMAC signature.
   Loads user principal into Spring's SecurityContext.

Step 3 [TicketController]:
   Spring validates fields using Bean Validation (@Valid).
   Passes CreateTicketRequest and current UserPrincipal to TicketService.

Step 4 [TicketService]:
   Fetches the Customer entity from UserRepository.
   Instantiates new Ticket with status OPEN.
   Calls ticketRepository.save(ticket).

Step 5 [Hibernate / MySQL]:
   Hibernate generates SQL: INSERT INTO tickets (title, description, status, ...) VALUES (...).
   Database persists record and assigns generated ID (e.g. ID #1).

Step 6 [Response]:
   TicketService maps saved Ticket entity to TicketResponseDto.
   Controller wraps DTO in ApiResponse.success(...) and returns HTTP 201 Created.
   React receives response and navigates to the Ticket Detail page.
```
