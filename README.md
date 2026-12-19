# 🔐 Secure Wallet API

A Secure Digital Wallet REST API built using **Java, Spring Boot, and PostgreSQL**, focused on reliable financial transactions, data consistency, and secure backend development.

The project aims to implement double-entry bookkeeping, idempotent transaction processing, and pessimistic locking to handle concurrent financial operations safely.

> 🚧 **Status: Under Development**

## 🎯 Project Overview

The Secure Wallet API is designed to simulate the backend of a digital wallet application.

Users will be able to create accounts, manage wallets, and perform financial operations such as deposits, withdrawals, and wallet-to-wallet transfers.

The primary focus is on understanding and implementing the backend engineering principles required to maintain financial consistency and transaction integrity.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Application framework |
| Spring Data JPA | Database interaction |
| Hibernate | ORM implementation |
| PostgreSQL | Relational database |
| Maven | Dependency and build management |
| BCrypt | Password hashing |
| Jakarta Validation | Request validation |
| IntelliJ IDEA | Development environment |

## ✨ Key Features

### Implemented / In Progress

- **User Registration:** Register users with validated input.
- **Password Hashing:** Secure password storage using BCrypt.
- **DTO Pattern:** Separate request and response objects from database entities.
- **Global Exception Handling:** Centralize application error handling.
- **Relational Database Design:** Structured database schema with primary keys, foreign keys, and constraints.

### Planned Features

- **Wallet Management:** Create and manage multiple user wallets.
- **Double-Entry Bookkeeping:** Record every financial movement using corresponding debit and credit entries.
- **Idempotency:** Prevent duplicate transactions when clients retry requests.
- **Pessimistic Locking:** Handle concurrent wallet operations and prevent balance inconsistencies.
- **Transactional Operations:** Maintain atomicity when processing financial transfers.
- **Transaction History:** Retrieve wallet-specific financial records.

## 🏗️ Architecture

The application follows a layered architecture to separate responsibilities.

```text
Client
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

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses |
| Service | Contains business logic |
| Repository | Performs database operations |
| Entity | Represents database tables |
| DTO | Controls incoming and outgoing data |
| Exception | Handles application errors |
| Config | Defines application configurations |

## 🗄️ Database Design

The database is designed around four primary entities:

| Table | Purpose |
|---|---|
| `users` | Stores registered user information |
| `wallets` | Stores wallet details and balances |
| `transactions` | Stores financial transaction information |
| `ledger_entries` | Records individual debit and credit entries |

### Entity Relationships

- One user can own multiple wallets.
- One user can initiate multiple transactions.
- One transaction can contain multiple ledger entries.
- One wallet can have multiple ledger entries.

UUIDs are used as entity identifiers, while `NUMERIC(19,4)` is used for financial amounts to maintain decimal precision.

## 💰 Financial Transaction Design

The application follows the double-entry bookkeeping principle.

For example, transferring ₹500 from Wallet A to Wallet B creates two ledger entries:

| Wallet | Entry Type | Amount |
|---|---|---:|
| Wallet A | DEBIT | ₹500 |
| Wallet B | CREDIT | ₹500 |

Every completed transfer must have equal total debit and credit amounts.

Wallet balance updates and ledger entries must be committed atomically to prevent partial financial operations.

## 🔒 Security and Consistency

The project focuses on the following principles:

- Passwords are hashed before being stored.
- Sensitive information is excluded from API responses.
- Database constraints enforce data integrity.
- Idempotency keys prevent duplicate transaction processing.
- Pessimistic locking helps prevent conflicting concurrent wallet operations.
- Database transactions maintain consistency across multiple operations.

## 🚀 Getting Started

### Prerequisites

- Java (version specified in `pom.xml`)
- PostgreSQL
- Maven (or the included Maven Wrapper)
- IntelliJ IDEA or another Java IDE

### 1. Clone the Repository

```bash
git clone https://github.com/sahu05amarjeet-gif/Secure-wallet-api.git
```

```bash
cd Secure-wallet-api
```

### 2. Create PostgreSQL Database

Create a database in PostgreSQL:

```sql
CREATE DATABASE wallet_db;
```

Create the required tables and constraints using your database schema SQL scripts.

**Note:** The application uses Hibernate schema validation. The required database tables must exist before starting the application.

### 3. Configure Environment Variables

Configure the following environment variables:

```text
DB_USERNAME=your_postgres_username
DB_PASSWORD=your_postgres_password
```

Configure your `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/wallet_db
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Never commit actual database credentials or other secrets.

### 4. Run the Application

Using Maven Wrapper:

**Linux / macOS**

```bash
./mvnw spring-boot:run
```

**Windows**

```cmd
mvnw.cmd spring-boot:run
```

The application will start on:

```text
http://localhost:8080
```

## 📡 API Endpoints

### User Registration

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/user/register` | Register a new user |

Example request:

```json
{
  "userName": "amar",
  "dob": "2005-05-15",
  "userPhoneNumber": "9876543210",
  "userEmail": "amar@example.com",
  "password": "your_password"
}
```

The endpoint uses request validation and returns a response DTO without exposing sensitive password information.

More endpoints will be documented as development progresses.

## 📚 Key Concepts Being Explored

This project is also a practical learning experience involving:

- REST API development
- Dependency Injection and IoC
- JPA entity relationships
- DTOs and request validation
- Database normalization
- Transaction management
- Double-entry bookkeeping
- Idempotency
- Concurrency control and pessimistic locking
- Exception handling
- Secure password management

## 🗺️ Development Roadmap

- [x] Initial relational database design
- [x] PostgreSQL table creation and constraints
- [x] Initial JPA entity mappings
- [x] User registration request DTO
- [x] PasswordEncoder configuration
- [x] User registration controller
- [ ] Complete and test registration workflow
- [ ] Global exception handling
- [ ] Wallet creation and management
- [ ] Transaction processing
- [ ] Double-entry ledger implementation
- [ ] Idempotency implementation
- [ ] Pessimistic locking
- [ ] Integration and concurrency testing
- [ ] API documentation

*Roadmap items should be updated as implementation and testing are completed.*

## 👨‍💻 Developer

**Amarjeet Sahu**

Computer Science & Engineering Student

GitHub: [@sahu05amarjeet-gif](https://github.com/sahu05amarjeet-gif)

---

This project is being developed as a hands-on exploration of backend engineering, database design, and financial transaction management.
