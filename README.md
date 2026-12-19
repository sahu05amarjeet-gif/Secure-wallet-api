Secure Wallet API

A Spring Boot and PostgreSQL digital wallet backend engineered around real-world financial integrity guarantees: double-entry bookkeeping, pessimistic locking, and idempotent transactions.

🚧 Status: Actively in development (Ticket 2: Entities & Precision Modeling).

Why This Project?

Most toy wallet apps simply run UPDATE wallets SET balance = balance - 500. In production fintech systems, that breaks quickly under network retries, concurrent requests, and audit requirements.

This API is designed to solve three core problems:

Double-Entry Bookkeeping: Every transfer records an immutable debit and credit pair in a ledger rather than silently overwriting balances. Money can never appear out of thin air or vanish without a trail.

Pessimistic Locking: Concurrent transfers targeting the same wallet row are serialized at the database level (SELECT ... FOR UPDATE), preventing race conditions and double-spending.

Idempotency: Clients send a unique idempotency key with every transfer request. Retried requests return the original result instead of charging a user twice.

Tech Stack

Language & Framework: Java, Spring Boot (Web, Data JPA, Validation, Security)

Database: PostgreSQL (NUMERIC precision for monetary values)

Migrations: Flyway

Security: Spring Security + JWT (planned)

Testing: JUnit 5, Spring Boot Test, concurrency integration tests (planned)

Development Roadmap

[x] Ticket 1: Project Setup & Core Domain Schema

[ ] Ticket 2: Entities & Precision Modeling (BigDecimal, zero floating-point math) (In Progress)

[ ] Ticket 3: Repositories & Pessimistic Locking

[ ] Ticket 4: Double-Entry Transfer Service & Idempotency

[ ] Ticket 5: API Layer, DTOs & Global Exception Handling

[ ] Ticket 6: Security Layer (JWT & Wallet Ownership Authorization)

[ ] Ticket 7: Concurrency & Integration Testing

Getting Started

Prerequisites

Java 17+ (or 21+)

Maven or Gradle

PostgreSQL

Local Setup

Clone the repository:

git clone https://github.com/sahu05amarjeet-gif/Secure-wallet-api
cd secure-wallet-api

Create a local PostgreSQL database (e.g., secure_wallet).

Configure your database credentials in src/main/resources/application.yml (or via environment variables).

Run the application:

./mvnw spring-boot:run

License

This project is open source and available under the MIT License.
