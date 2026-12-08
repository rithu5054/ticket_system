# AI Customer Support & Ticket Intelligence System

> **A Production-Grade Full-Stack Helpdesk Platform with Human-in-the-Loop AI Intelligence**  
> Built with Spring Boot 3, Spring Data JPA, Spring Security, JWT, MySQL/H2, React, Axios, and Configurable LLM Services.

---

## 1. Problem Statement

Traditional customer support platforms suffer from two major bottlenecks:
1. **Manual Triage Delay**: Support agents manually read, categorize, prioritize, and assess the urgency of hundreds of incoming customer inquiries every day. This creates delays and leads to missed SLAs on critical issues (e.g. duplicate billing, production outages).
2. **Risky AI Autopilot**: Many attempts to automate customer support using AI fail because models hallucinate incorrect policies, give bad refunds, or frustrate customers by sending unverified automated replies.

---

## 2. Project Objective

The **AI Customer Support & Ticket Intelligence System** solves this by establishing a **Human-in-the-Loop** architecture:
* When a ticket is submitted, an LLM evaluates the issue description to extract structured metadata: **Category**, **Urgency/Priority**, **Customer Sentiment**, a **1-2 sentence Executive Summary**, and a **Drafted Response**.
* **CRITICAL GUARDRAIL**: The AI **NEVER** automatically sends messages to customers. Support agents inspect the AI analysis, review the suggested response, edit or add account-specific details, and manually click send.
* This delivers 5x faster support agent productivity while retaining 100% human accountability.

---

## 3. Key Features

### For Customers:
* **Registration & Secure Login**: Passwords hashed using BCrypt, authenticated via stateless JWT tokens.
* **Ticket Submission**: Clean, validated ticket creation form (title, category, priority, description).
* **Isolated Ticket Access**: Customers can only view and interact with their own tickets. Access to other customers' data is strictly prohibited and blocked at the service level.
* **Real-Time Conversation Thread**: Customers can post replies and view updates from support agents.

### For Support Agents:
* **Triage Command Center**: Real-time metrics on Open, High-Priority, In-Progress, and Resolved tickets.
* **Search & Multi-Criteria Filtering**: Filter tickets by status, priority, category, or search keywords across title/description with pagination.
* **One-Click AI Analysis**: Triggers AI intelligence to parse ticket sentiment, priority, category, and executive summary.
* **Human-in-the-Loop Response Editor**: Click `[Use Response in Reply Box]` to copy the AI-generated draft into the editor, tweak the text, and manually reply to the customer.
* **Lifecycle Management**: Update ticket status (OPEN &rarr; IN_PROGRESS &rarr; RESOLVED &rarr; CLOSED), change category, or escalate priority.

### For Administrators:
* **System Analytics Dashboard**: Aggregate metrics on total registered users, customer/agent ratio, total ticket volumes, and priority distribution.
* **User & Role Administration**: Inspect all registered accounts and dynamically adjust user roles (`ROLE_CUSTOMER`, `ROLE_AGENT`, `ROLE_ADMIN`).

---

## 4. Technology Stack

### Backend
* **Java 17+**: Core programming language.
* **Spring Boot 3.2.x**: Enterprise backend framework.
* **Spring Web**: RESTful API endpoints and JSON serialization.
* **Spring Data JPA & Hibernate**: Object-relational mapping and database persistence.
* **Spring Security 6 & JJWT (0.12.5)**: Stateless authentication, BCrypt password hashing, and role-based access control.
* **Bean Validation (Jakarta Validation)**: Strong DTO input validation (`@NotBlank`, `@Email`, `@Size`).
* **MySQL & H2 Database**: Production relational storage with MySQL; zero-setup in-memory fallback with H2.
* **Maven**: Build and dependency management.

### Frontend
* **React 18**: Component-based user interface.
* **Vite**: Ultra-fast build tool and development server.
* **React Router v6**: Client-side routing with role-based `ProtectedRoute` guards.
* **Axios**: HTTP client with request/response interceptors for automatic JWT injection and 401 handling.
* **Lucide React**: Modern SVG icon library.
* **Modern Vanilla CSS**: Custom property design tokens, responsive grid/flexbox layouts, cards, status badges, and loading states.

### AI / Intelligence Layer
* **Configurable LLM Service**: Supports OpenAI, Gemini, or any OpenAI-compatible endpoint via HTTP POST.
* **Intelligent Rule-Based Mock Fallback**: If no `LLM_API_KEY` is configured or if the external API fails, the backend automatically falls back to an intelligent heuristic NLP engine that detects keywords, sentiment, urgency, and crafts realistic draft responses. **The ticketing system never crashes.**

---

## 5. System Architecture

```
                                  +-----------------------+
                                  |     React Frontend    |
                                  |  (Port 5173 / Axios)  |
                                  +-----------+-----------+
                                              |
                                              | HTTP Requests + JWT Bearer
                                              v
+-----------------------------------------------------------------------------------------+
|                                  Spring Boot Monolith (Port 8080)                       |
|                                                                                         |
|  +-----------------------------------------------------------------------------------+  |
|  |                             Security & Filter Layer                               |  |
|  |     [CorsFilter] -> [JwtAuthenticationFilter] -> [SecurityFilterChain (RBAC)]     |  |
|  +------------------------------------------+----------------------------------------+  |
|                                             |                                           |
|                                             v                                           |
|  +-----------------------------------------------------------------------------------+  |
|  |                               Controller Layer (REST)                             |  |
|  |  AuthController | TicketController | TicketMessageController | AIController | Admin  |  |
|  +------------------------------------------+----------------------------------------+  |
|                                             | Validated DTOs                            |
|                                             v                                           |
|  +-----------------------------------------------------------------------------------+  |
|  |                                 Service Layer                                     |  |
|  |       AuthService  |  TicketService  |  TicketMessageService  |  AdminService       |  |
|  +---------------------+--------------------+--------------------+-------------------+  |
|                        |                    |                                           |
|                        |                    v                                           |
|                        |       +----------------------------+      External LLM API     |
|                        |       |    AI Intelligence Layer   | ------------------------> |
|                        |       |  LLMClient / MockAIService | <------------------------ |
|                        |       +----------------------------+     Structured JSON       |
|                        v                                                                |
|  +-----------------------------------------------------------------------------------+  |
|  |                             Repository Layer (Spring Data)                        |  |
|  |       UserRepository | TicketRepository | MessageRepository | AIAnalysisRepository   |  |
|  +------------------------------------------+----------------------------------------+  |
|                                             | Hibernate ORM                             |
|                                             v                                           |
+-----------------------------------------------------------------------------------------+
                                              |
                                              v
                              +-------------------------------+
                              |    Relational Database        |
                              |  (MySQL 8.0 / In-Memory H2)   |
                              +-------------------------------+
```

---

## 6. Database Design & Entity Relationships

```
+--------------------+            1:N            +---------------------+
|       users        | <------------------------ |       tickets       |
+--------------------+                           +---------------------+
| id (PK)            |                           | id (PK)             |
| name               |                           | title               |
| email (UNIQUE)     |                           | description         |
| password (HASHED)  |                           | status              |
| role               |                           | category            |
| created_at         |                           | priority            |
+--------------------+                           | customer_id (FK)    |
      ^         ^                                | assigned_agent (FK) |
      |         |                                | created_at          |
      | 1:N     | 1:N                            | updated_at          |
      |         |                                +---------------------+
      |         |                                     | 1:N         | 1:1
      |         |                                     v             v
      |         |        +---------------------------------+   +---------------------+
      |         +------- |         ticket_messages         |   |     ai_analyses     |
      |                  +---------------------------------+   +---------------------+
      |                  | id (PK)                         |   | id (PK)             |
      +----------------- | message                         |   | category            |
       (sender_id FK)    | ticket_id (FK)                  |   | priority            |
                         | sender_id (FK)                  |   | sentiment           |
                         | created_at                      |   | summary             |
                         +---------------------------------+   | suggested_response  |
                                                               | ticket_id (FK, UNQ) |
                                                               | created_at          |
                                                               +---------------------+
```

### Entity Summary:
1. **User**: Represents Customers, Support Agents, and Admins. Passwords hashed using BCrypt.
2. **Ticket**: Stores customer support inquiries. Linked to Customer (`ManyToOne`) and optional Assigned Agent (`ManyToOne`).
3. **TicketMessage**: Conversation thread messages. Linked to Ticket (`ManyToOne`) and Sender (`ManyToOne`).
4. **AIAnalysis**: AI-generated triage assessment and suggested draft response. Linked to Ticket (`OneToOne`).

---

## 7. REST API Endpoints

### Authentication (`/api/auth`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register new user account |
| `POST` | `/api/auth/login` | Public | Authenticate user & return JWT |

### Tickets (`/api/tickets`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/tickets` | Authenticated | Create a new ticket |
| `GET` | `/api/tickets` | Authenticated | Get tickets (Customer: own tickets; Agent/Admin: filtered queue) |
| `GET` | `/api/tickets/{id}` | Authenticated | Get ticket details (Customer restricted to own) |
| `PUT` | `/api/tickets/{id}` | Agent, Admin | Update status, priority, category, or assigned agent |
| `DELETE` | `/api/tickets/{id}` | Creator, Admin| Delete a ticket |
| `GET` | `/api/tickets/recent` | Authenticated | Get 5 most recent tickets |
| `GET` | `/api/tickets/stats/customer` | Customer | Get ticket statistics for customer dashboard |
| `GET` | `/api/tickets/stats/agent` | Agent, Admin | Get ticket statistics for agent dashboard |

### Conversation Messages (`/api/tickets/{ticketId}/messages`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/tickets/{ticketId}/messages` | Authenticated | Send message in ticket thread |
| `GET` | `/api/tickets/{ticketId}/messages` | Authenticated | Get all messages for ticket thread |

### AI Ticket Intelligence (`/api/tickets/{ticketId}`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/tickets/{ticketId}/analyze` | Agent, Admin | Trigger AI analysis on ticket |
| `GET` | `/api/tickets/{ticketId}/analysis` | Agent, Admin | Retrieve saved AI analysis report |

### Administration (`/api/admin`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/admin/users` | Admin | Get list of all registered users |
| `PUT` | `/api/admin/users/{id}/role` | Admin | Update a user's role |
| `GET` | `/api/admin/statistics` | Admin | Get aggregate system & ticket statistics |

---

## 8. Step-by-Step AI Intelligence Workflow

```
Customer submits Ticket: "Charged twice for monthly subscription"
                              |
                              v
             Saved in MySQL (Status: OPEN)
                              |
                              v
          Support Agent opens Ticket in Web Portal
                              |
                              v
             Agent clicks "[Run AI Analysis]"
                              |
                              v
   Spring Boot calls LLM Service (OpenAI / Gemini / Mock)
                              |
                              v
               LLM returns Structured JSON:
               {
                 "category": "BILLING",
                 "priority": "HIGH",
                 "sentiment": "NEGATIVE",
                 "summary": "Customer charged twice for subscription.",
                 "suggestedResponse": "We apologize for the duplicate charge..."
               }
                              |
                              v
        Saved in `ai_analyses` table (OneToOne with Ticket)
                              |
                              v
      Displayed in Agent UI with Visual Intelligence Badges
                              |
                              v
  Agent clicks "[Use Response in Reply Box]" to copy draft
                              |
                              v
  Agent reviews & customizes draft with account details
                              |
                              v
    Agent clicks "[Send Message]" -> Customer receives reply!
```

---

## 9. Environment Variables Configuration

Copy `.env.example` to `.env` or set environment variables in your terminal:

| Variable | Description | Default Value |
|---|---|---|
| `DATABASE_URL` | MySQL JDBC connection string | `jdbc:mysql://localhost:3306/ticket_system?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DATABASE_USERNAME` | MySQL database username | `root` |
| `DATABASE_PASSWORD` | MySQL database password | *(empty)* |
| `JWT_SECRET` | 256-bit secret key for signing JWTs | `404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970` |
| `JWT_EXPIRATION_MS` | JWT expiration time in ms (24h) | `86400000` |
| `LLM_PROVIDER` | AI Provider (`mock`, `openai`, `gemini`, `generic`) | `mock` |
| `LLM_API_KEY` | Real API key for OpenAI / Gemini | *(empty - defaults to intelligent mock)* |
| `LLM_MODEL` | AI Model name | `gpt-4o-mini` |
| `LLM_ENDPOINT` | External LLM completions endpoint | `https://api.openai.com/v1/chat/completions` |
| `SERVER_PORT` | Backend HTTP server port | `8080` |

---

## 10. How to Run the Application

### Pre-requisites:
* Java 17 or higher
* Node.js v18+ and npm
* MySQL 8.0 (optional - you can run with `--spring.profiles.active=h2` for instant zero-setup mode)

### 1. Run the Backend:

#### Option A: Running with In-Memory H2 (Instant Zero-Setup Demo)
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
* Backend starts at `http://localhost:8080`
* H2 Database Console available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:ticketdb`, User: `sa`, Password: *(blank)*)

#### Option B: Running with MySQL
1. Ensure MySQL is running on port 3306.
2. Set your MySQL password in `.env` or run:
```bash
cd backend
mvn spring-boot:run
```
* Spring Data JPA will automatically create the `ticket_system` database and tables.

### 2. Run the Frontend:
In a separate terminal:
```bash
cd frontend
npm install
npm run dev
```
* Open `http://localhost:5173` in your browser.

---

## 11. Pre-Seeded Demo Accounts

When the application boots with an empty database, `DataInitializer.java` automatically seeds sample data and accounts:

| Role | Email | Password | Access |
|---|---|---|---|
| **Customer** | `customer@ticketsystem.com` | `Customer@123` | Customer Dashboard, Create Ticket, My Tickets |
| **Support Agent** | `agent@ticketsystem.com` | `Agent@123` | Agent Dashboard, Ticket Queue, AI Triage, Response Box |
| **Administrator** | `admin@ticketsystem.com` | `Admin@123` | Admin Dashboard, System Metrics, User Management |

*(Convenient 1-click login fill buttons are provided on the Login screen!)*

---

## 12. Running Automated Tests

Execute backend unit and integration tests:
```bash
cd backend
mvn test
```

Included tests verify:
* User registration and duplicate email rejection (`AuthServiceTest`)
* Customer isolation and unauthorized access rejection (`TicketServiceTest`)
* AI rule-based triage detection and LLM fallback resilience (`AIServiceTest`)

---

## 13. Future Roadmap

* **Email Notifications**: Dispatch transactional emails via Spring Mail when an agent replies or resolves a ticket.
* **File Attachments**: Allow customers to attach screenshots and logs to tickets using S3 or local storage.
* **SLA Tracking**: Automated countdown timers warning agents when tickets approach SLA breach thresholds.
