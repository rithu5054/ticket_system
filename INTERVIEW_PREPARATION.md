# Interview Preparation Guide: 35 Project-Specific Questions & Answers

> **For**: 6 LPA Java Backend Placement Interviews  
> **Format**: Question &rarr; Simple Answer &rarr; Concept Tested &rarr; Code Location in this Repository

---

### Q1: Tell me about your project.
* **Simple Answer**: "I built an AI Customer Support and Ticket Intelligence System. It's a full-stack platform built with Spring Boot 3, Spring Data JPA, Spring Security with JWT, MySQL, and React. Customers can create and track support tickets, while support agents use an integrated LLM to analyze tickets for sentiment, urgency, and category, and get a drafted response. Crucially, the AI operates under a human-in-the-loop design—it never sends replies automatically. Agents must review and approve suggested responses before they reach customers."
* **Concept Tested**: High-level system overview, elevator pitch, and tech stack articulation.
* **Code Location**: Entire codebase / [`README.md`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/README.md).

---

### Q2: What exact problem does your project solve?
* **Simple Answer**: "Customer support teams face massive ticket backlogs and slow manual triage. At the same time, completely autonomous AI bots often hallucinate and cause compliance or customer trust issues. My project provides automated intelligence (sentiment, priority, category, drafted response) to speed up agents by 5x while keeping a human agent in the loop to verify every outgoing response."
* **Concept Tested**: Business problem understanding & AI safety/governance.
* **Code Location**: [`README.md`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/README.md) Section 1 & 2.

---

### Q3: Why did you choose Spring Boot over other frameworks?
* **Simple Answer**: "Spring Boot provides rapid application development through opinionated starter dependencies and auto-configuration. It eliminates boilerplate XML configuration, provides built-in embedded web servers, and seamlessly integrates with Spring Data JPA and Spring Security, making it the industry standard for enterprise backend systems."
* **Concept Tested**: Framework selection rationale.
* **Code Location**: [`backend/pom.xml`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/pom.xml).

---

### Q4: Why did you choose MySQL over a NoSQL database like MongoDB?
* **Simple Answer**: "Customer support ticketing involves highly relational data with strict ACID transaction guarantees. A customer owns tickets, tickets have conversation messages, and tickets link to assigned agents and AI intelligence reports. Relational foreign key constraints and transactional integrity prevent orphaned messages and maintain data consistency."
* **Concept Tested**: SQL vs. NoSQL trade-offs and relational modeling.
* **Code Location**: [`backend/src/main/resources/schema-mysql.sql`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/resources/schema-mysql.sql).

---

### Q5: Why use JPA and Hibernate instead of raw JDBC?
* **Simple Answer**: "With raw JDBC, developers must manually write SQL, handle connection pooling, and map `ResultSet` columns to Java objects line-by-line. Hibernate handles object-relational mapping (ORM) automatically, detects dirty entities to auto-update tables, manages connection pooling via HikariCP, and shields code from database-specific SQL dialect differences."
* **Concept Tested**: ORM benefits vs. JDBC boilerplate.
* **Code Location**: [`backend/src/main/java/com/ticketsystem/entity/Ticket.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/entity/Ticket.java).

---

### Q6: What is a REST API and what conventions did you follow?
* **Simple Answer**: "REST (Representational State Transfer) is an architectural style for designing networked APIs using standard HTTP methods. In this project, I adhered to REST conventions: nouns for resource URIs (`/api/tickets`), proper HTTP verbs (`GET` to fetch, `POST` to create, `PUT` to update, `DELETE` to remove), and standard HTTP status codes (`200 OK`, `201 Created`, `400 Bad Request`, `403 Forbidden`, `404 Not Found`)."
* **Concept Tested**: REST architectural principles.
* **Code Location**: [`backend/src/main/java/com/ticketsystem/controller/TicketController.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/controller/TicketController.java).

---

### Q7: Explain your backend layered architecture.
* **Simple Answer**: "I followed a clean 3-tier modular architecture:
1. **Controller Layer**: Handles incoming HTTP requests, performs input validation, and maps DTOs.
2. **Service Layer**: Houses core business logic, access control rules, and orchestrates calls to repositories and AI.
3. **Repository Layer**: Extends Spring Data `JpaRepository` to perform database operations."
* **Concept Tested**: Separation of Concerns (SoC).
* **Code Location**: Packages `com.ticketsystem.controller`, `.service`, `.repository`.

---

### Q8: What is a Controller and should it contain business logic?
* **Simple Answer**: "A Controller is an entry point annotated with `@RestController` that handles HTTP protocol concerns (headers, query parameters, status codes). It should **never** contain business logic. Putting business logic in controllers violates the Single Responsibility Principle, makes unit testing difficult, and prevents code reuse across different API channels."
* **Concept Tested**: Single Responsibility Principle and MVC patterns.
* **Code Location**: [`TicketController.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/controller/TicketController.java).

---

### Q9: What is a Service and why is it annotated with `@Service`?
* **Simple Answer**: "The Service layer coordinates business workflows, applies security validation (e.g. checking if a customer owns a ticket), and executes database transactions with `@Transactional`. The `@Service` annotation is a Spring stereotype that registers the class as a Spring Bean in the IoC container."
* **Concept Tested**: Business logic encapsulation & Spring stereotype annotations.
* **Code Location**: [`TicketService.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/service/TicketService.java).

---

### Q10: What is a Repository and how does Spring Data JPA implement it?
* **Simple Answer**: "A Repository is an abstraction over data storage. In Spring Data JPA, by simply creating an interface that extends `JpaRepository<Ticket, Long>`, Spring generates the implementation proxy at runtime with built-in methods like `save()`, `findById()`, and `delete()`, as well as parsing custom method names into SQL queries."
* **Concept Tested**: Data Access Object (DAO) pattern and Spring dynamic proxies.
* **Code Location**: [`TicketRepository.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/repository/TicketRepository.java).

---

### Q11: Why use DTOs instead of exposing JPA Entities directly?
* **Simple Answer**: "Exposing JPA entities directly creates three major problems:
1. **Security**: Entities like `User` hold password hashes that could be leaked to the client.
2. **Infinite JSON Recursion**: Bidirectional JPA relationships cause circular references and stack overflow errors during JSON serialization.
3. **Coupling**: Exposing entities couples your database table schema directly to client contracts, making future database refactoring break client apps."
* **Concept Tested**: API security, decoupling, and domain boundary isolation.
* **Code Location**: [`TicketResponseDto.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/dto/ticket/TicketResponseDto.java) and [`UserSummaryDto.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/dto/auth/UserSummaryDto.java).

---

### Q12: What is Dependency Injection (DI) and Inversion of Control (IoC)?
* **Simple Answer**: "Inversion of Control means handing over the responsibility of object creation and lifecycle management to a container (the Spring IoC container). Dependency Injection is the mechanism where the container provides dependent objects to a class. I used constructor injection because it ensures immutability (`final` fields) and simplifies unit testing with Mockito."
* **Concept Tested**: Core Spring framework architecture.
* **Code Location**: Constructors throughout `TicketService`, `AuthService`, etc.

---

### Q13: What is the difference between Authentication and Authorization?
* **Simple Answer**: "Authentication verifies **who you are** (e.g. validating email and password during login). Authorization verifies **what you are allowed to do** (e.g. allowing an Agent to trigger AI analysis, but blocking a Customer from viewing another customer's ticket)."
* **Concept Tested**: Security fundamentals.
* **Code Location**: [`SecurityConfig.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/security/SecurityConfig.java) and [`TicketService.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/service/TicketService.java).

---

### Q14: How does JWT work in this system?
* **Simple Answer**: "When a user logs in with valid credentials, the server signs a token using HMAC-SHA256 and a secret key (`JWT_SECRET`), embedding the user's email and role. The React client stores this token in `localStorage` and includes it in the `Authorization: Bearer <token>` header for subsequent requests. The server verifies the token signature statelessly on every request via `JwtAuthenticationFilter` without querying the database session."
* **Concept Tested**: Stateless token-based authentication.
* **Code Location**: [`JwtUtils.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/security/JwtUtils.java) and [`JwtAuthenticationFilter.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/security/JwtAuthenticationFilter.java).

---

### Q15: Why JWT instead of traditional HTTP Sessions?
* **Simple Answer**: "Traditional session-based authentication requires storing session state in server memory. If you scale to multiple backend servers, you need sticky sessions or a shared Redis session store. JWT is stateless: the token itself contains the user identity and signature, allowing any server instance to validate the request without shared server memory."
* **Concept Tested**: Scalability and architectural trade-offs.
* **Code Location**: `SecurityConfig.java` (`SessionCreationPolicy.STATELESS`).

---

### Q16: How are passwords stored securely?
* **Simple Answer**: "Passwords are never stored in plain text. We use Spring Security's `BCryptPasswordEncoder`. BCrypt uses an adaptive hashing function with a randomly generated salt. The salt ensures that identical passwords yield different hashes, preventing rainbow table attacks. The work factor makes brute-force attacks computationally infeasible."
* **Concept Tested**: Cryptographic hashing and salt.
* **Code Location**: [`AuthService.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/service/AuthService.java) and [`SecurityConfig.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/security/SecurityConfig.java).

---

### Q17: How are user roles implemented and checked?
* **Simple Answer**: "We define an enum `Role` with values `ROLE_CUSTOMER`, `ROLE_AGENT`, and `ROLE_ADMIN`. When the user is authenticated, Spring Security loads these into `GrantedAuthority`. In `SecurityConfig.java`, we use `hasRole('ADMIN')` and `hasAnyRole('AGENT', 'ADMIN')` to secure route endpoints."
* **Concept Tested**: Role-Based Access Control (RBAC).
* **Code Location**: [`Role.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/entity/Role.java) and [`SecurityConfig.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/security/SecurityConfig.java).

---

### Q18: How do you protect customer data from unauthorized viewing?
* **Simple Answer**: "We enforce ownership checks in `TicketService.java`. When fetching a ticket by ID, if the authenticated user has `ROLE_CUSTOMER`, we check `ticket.getCustomer().getId().equals(currentUser.getId())`. If they don't match, we immediately throw an `UnauthorizedException` (403 Forbidden). This prevents horizontal privilege escalation (IDOR vulnerabilities)."
* **Concept Tested**: Multi-tenant data isolation and Insecure Direct Object Reference (IDOR) prevention.
* **Code Location**: [`TicketService.java#getTicketById`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/service/TicketService.java).

---

### Q19: What is Bean Validation and where did you use it?
* **Simple Answer**: "Bean Validation is a declarative way to validate fields using annotations like `@NotBlank`, `@Email`, and `@Size`. In our request DTOs (`RegisterRequest`, `CreateTicketRequest`), we annotate fields with constraints. Adding `@Valid` before the `@RequestBody` in the controller triggers automatic validation. If validation fails, `GlobalExceptionHandler` formats a 400 Bad Request response."
* **Concept Tested**: Declarative input validation.
* **Code Location**: [`CreateTicketRequest.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/dto/ticket/CreateTicketRequest.java) and [`GlobalExceptionHandler.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/exception/GlobalExceptionHandler.java).

---

### Q20: How does centralized error handling work?
* **Simple Answer**: "We use `@RestControllerAdvice` in `GlobalExceptionHandler.java`. It catches exceptions thrown across all controllers (`ResourceNotFoundException`, `BadRequestException`, `AccessDeniedException`) and converts them into structured `ErrorResponse` objects with standard status codes. It ensures Java stack traces are never exposed to the frontend."
* **Concept Tested**: Cross-cutting concerns and exception handling.
* **Code Location**: [`GlobalExceptionHandler.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/exception/GlobalExceptionHandler.java).

---

### Q21: How does the AI analysis feature work end-to-end?
* **Simple Answer**: "When an agent clicks 'Run AI Analysis', the frontend sends `POST /api/tickets/{id}/analyze`. The backend calls `AIService.analyzeTicket(title, description)`. The AI service prompts the LLM with instructions to return strict JSON containing category, priority, sentiment, summary, and suggested response. The backend parses this JSON, saves it to the `ai_analyses` table linked to the ticket, and returns it to the agent UI."
* **Concept Tested**: LLM integration workflow and structured output parsing.
* **Code Location**: [`AIAnalysisService.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/service/AIAnalysisService.java) and [`LLMClientService.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/ai/LLMClientService.java).

---

### Q22: Why doesn't the AI automatically send responses to customers?
* **Simple Answer**: "This is a deliberate safety design called **Human-in-the-Loop**. Autonomous LLMs can hallucinate incorrect refund amounts, misinterpret nuance, or sound robotic. By requiring human review, the support agent can check facts, personalize the message, and maintain full accountability."
* **Concept Tested**: Responsible AI design, human-in-the-loop, and risk mitigation.
* **Code Location**: [`AIAnalysisCard.jsx`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/frontend/src/components/ticket/AIAnalysisCard.jsx) and [`TicketDetailPage.jsx`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/frontend/src/pages/shared/TicketDetailPage.jsx).

---

### Q23: What happens if the external LLM API fails or is down?
* **Simple Answer**: "We designed `LLMClientService` with resilience: it wraps the external API call in a `try-catch` block. If the API key is missing, network fails, or timeout occurs, it logs a warning and falls back to `MockAIService` (a rule-based heuristic classifier). Crucially, this failure does **not** crash ticket creation, customer viewing, or normal support operations."
* **Concept Tested**: Fault tolerance and graceful degradation.
* **Code Location**: [`LLMClientService.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/ai/LLMClientService.java).

---

### Q24: How does search and filtering work in the agent ticket queue?
* **Simple Answer**: "In `TicketRepository.java`, we wrote a JPQL query using `@Query` with named parameters. It checks `(:search IS NULL OR LOWER(t.title) LIKE ...) AND (:status IS NULL OR t.status = :status)`. If a filter is not provided, the condition evaluates to true and is ignored. This keeps search dynamic and efficient without complex external search engines."
* **Concept Tested**: Dynamic JPQL queries and database filtering.
* **Code Location**: [`TicketRepository.java#findWithFilters`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/repository/TicketRepository.java).

---

### Q25: How does pagination work?
* **Simple Answer**: "We use Spring Data's `Pageable` and `PageRequest.of(page, size, Sort)`. In SQL, Hibernate translates this to `LIMIT` and `OFFSET` clauses. Instead of loading 10,000 tickets into memory, the database only retrieves the exact requested page (e.g. 10 rows), dramatically reducing memory consumption and response latency."
* **Concept Tested**: Database pagination and performance optimization.
* **Code Location**: [`TicketController.java#getTickets`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/controller/TicketController.java).

---

### Q26: How does React communicate with Spring Boot?
* **Simple Answer**: "React communicates with Spring Boot over HTTP REST using Axios. In `axios.js`, an Axios request interceptor reads the JWT from `localStorage` and injects `Authorization: Bearer <token>` on every request. A response interceptor catches 401 errors and automatically redirects expired sessions to the login page."
* **Concept Tested**: Frontend-backend integration and HTTP interceptors.
* **Code Location**: [`frontend/src/api/axios.js`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/frontend/src/api/axios.js).

---

### Q27: What is CORS and how did you configure it?
* **Simple Answer**: "CORS (Cross-Origin Resource Sharing) is a browser security mechanism that blocks web pages from making AJAX requests to a different domain or port. Since React runs on port 5173 and Spring Boot on 8080, the browser blocks requests by default. We configured `CorsConfigurationSource` in `SecurityConfig.java` to explicitly allow requests from `http://localhost:5173`."
* **Concept Tested**: Web security and CORS headers.
* **Code Location**: [`SecurityConfig.java#corsConfigurationSource`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/security/SecurityConfig.java).

---

### Q28: How do you handle environment secrets?
* **Simple Answer**: "We never hardcode secrets like `JWT_SECRET`, database passwords, or `LLM_API_KEY` in source code. Instead, we use Spring Boot's `${VARIABLE_NAME}` placeholder syntax in `application.properties` to read from environment variables. We provide a safe `.env.example` file with placeholder values for other developers."
* **Concept Tested**: Security hygiene and 12-factor app configuration.
* **Code Location**: [`.env.example`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/.env.example) and [`application.properties`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/resources/application.properties).

---

### Q29: What was the most challenging part of this project?
* **Simple Answer**: "Designing a robust AI integration that guarantees structured JSON parsing and fault tolerance. External LLMs can return unpredictable formatting or fail due to rate limits. I solved this by implementing strict system prompts, markdown-stripping sanitizers, and a resilient fallback to an intelligent rule-based engine so the ticket system never breaks."
* **Concept Tested**: Problem-solving, engineering resilience, and technical maturity.
* **Code Location**: [`LLMClientService.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/ai/LLMClientService.java).

---

### Q30: What would you improve if you had another month?
* **Simple Answer**:
1. Add **WebSocket or Server-Sent Events (SSE)** for real-time live typing indicators and instant ticket queue updates.
2. Add **Transactional Email Notifications** using Spring Mail when tickets change status.
3. Integrate **Redis** for caching frequently accessed metrics on the Admin dashboard."
* **Concept Tested**: Technical vision and self-driven growth.
* **Code Location**: [`README.md` Future Roadmap](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/README.md).

---

### Q31: Why Monolith instead of Microservices?
* **Simple Answer**: "For this scope, a modular monolith is the superior architectural choice. Microservices introduce massive operational overhead—distributed transactions, network latency, service discovery, and complex deployment pipelines. A clean modular monolith provides clean package separation without distributed systems complexity."
* **Concept Tested**: Architectural trade-offs and pragmatic decision-making.

---

### Q32: What is `@Transactional` and what happens if an exception occurs?
* **Simple Answer**: "`@Transactional` marks a method to execute inside a database transaction. If the method completes successfully, Spring commits the transaction. If an unhandled `RuntimeException` is thrown, Spring automatically rolls back the transaction, ensuring partial or corrupt data is never saved to the database."
* **Concept Tested**: Transaction management and ACID rollback.
* **Code Location**: `TicketService.java` and `TicketMessageService.java`.

---

### Q33: What is the N+1 query problem and how do you avoid it?
* **Simple Answer**: "The N+1 problem occurs in ORMs when fetching a parent list executes 1 query, and accessing child entities on each parent executes N additional queries. We avoid it by using `FetchType.LAZY` on relationships (`@ManyToOne(fetch = FetchType.LAZY)`) and using DTO projections or `JOIN FETCH` queries when child records are needed."
* **Concept Tested**: JPA performance optimization.
* **Code Location**: [`Ticket.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/entity/Ticket.java) and [`TicketMessage.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/entity/TicketMessage.java).

---

### Q34: What is the purpose of `CommandLineRunner` in your project?
* **Simple Answer**: "In `DataInitializer.java`, we implement `CommandLineRunner`. Its `run()` method executes automatically right after the Spring Boot application context is fully loaded. We use it to check if the database is empty and automatically seed demo users (Admin, Agent, Customer) and sample tickets for instant out-of-the-box evaluation."
* **Concept Tested**: Spring Boot startup lifecycle.
* **Code Location**: [`DataInitializer.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/main/java/com/ticketsystem/config/DataInitializer.java).

---

### Q35: How did you write automated tests for this project?
* **Simple Answer**: "I wrote unit tests using JUnit 5 and Mockito. In `AuthServiceTest` and `TicketServiceTest`, we use `@Mock` to isolate repositories and `@InjectMocks` to test the business logic independently of a running database. This allows fast, reliable test execution in CI/CD pipelines."
* **Concept Tested**: Unit testing and Mockito mocking.
* **Code Location**: [`AuthServiceTest.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/test/java/com/ticketsystem/AuthServiceTest.java) and [`TicketServiceTest.java`](file:///c:/Users/Rithanya%20S/OneDrive/Desktop/ticket-system/backend/src/test/java/com/ticketsystem/TicketServiceTest.java).
