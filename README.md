# FinTech Transaction Processor

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.1-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![Build](https://img.shields.io/badge/Build-Passing-brightgreen?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)

## 📋 Project Summary

The **FinTech Transaction Processor** is a high-performance, production-grade backend service designed to handle financial account management and cross-currency money transfers. 

The system is engineered with a strong focus on **Data Integrity**, **Concurrency Control**, and **ACID compliance**. It features a robust architecture that prevents Race Conditions (e.g., lost updates during simultaneous transfers) using **Optimistic Locking**, ensuring that account balances remain accurate under high load.

## 🏗 Technical Architecture

The project adheres to a strict **Layered Architecture** with a clear separation of concerns, ensuring maintainability, scalability, and testability.

### Key Architectural Decisions

1.  **Service Interface Pattern:**
    -   **Decision:** The Business Logic Layer is split into `interfaces` (API) and `implementations` (Logic).
    -   **Reasoning:** This promotes **Loose Coupling**. Clients (Controllers) depend on abstractions, not concretions. It also facilitates easier Unit Testing by allowing behavior to be mocked (e.g., Mocking `ExchangeRateService` for transfer tests).

2.  **Optimistic Locking (@Version):**
    -   **Decision:** Leveraging JPA's `@Version` annotation on the `Account` entity.
    -   **Reasoning:** In a high-concurrency environment, locking the database (Pessimistic Locking) creates bottlenecks. Optimistic Locking allows multiple threads to read data but prevents "Double Spending" or "Lost Updates" by verifying the version at commit time. If a conflict occurs, a `OptimisticLockingFailureException` is thrown and handled globally.

3.  **Modern Java Records:**
    -   **Decision:** Using Java `record` types for DTOs.
    -   **Reasoning:** Provides immutable data carriers with concise syntax, reducing boilerplate code for API requests and responses.

### 🔄 Transaction Flow Diagram

```mermaid
sequenceDiagram
    participant C as Controller
    participant S as TransactionService
    participant E as ExchangeRateService
    participant R as Repository
    participant DB as Database

    C->>S: transfer(request)
    S->>R: findById(sourceId), findById(targetId)
    R-->>S: Account Entities
    
    alt Different Currencies
        S->>E: convert(amount, source, target)
        E-->>S: conversionRate
    end

    S->>S: validateBalance()
    S->>S: checkFraud(limit=100k)

    S->>S: updateBalances()
    
    S->>R: save(source), save(target)
    R->>DB: UPDATE accounts WHERE id=? AND version=?
    
    alt Version Match
        DB-->>R: Success
        S->>R: save(TransactionRecord)
        S-->>C: TransferResponse(SUCCESS)
    else Version Mismatch
        DB-->>R: OptimisticLockException
        R-->>S: Exception
        S-->>C: 409 Conflict
    end
```

## 🛠 Technology Stack

*   **Language:** Java 17
*   **Framework:** Spring Boot 3.2.1
*   **Database:** H2 In-Memory Database (Production-ready for PostgreSQL swap)
*   **ORM:** Spring Data JPA (Hibernate)
*   **Testing:** JUnit 5, Mockito, AssertJ
*   **Tools:** Lombok, Maven, OpenAPI / Swagger UI

## 🚀 Setup & Execution

### Prerequisites
*   JDK 17 or higher
*   Maven 3.x

### Installation

1.  Clone the repository:
    ```bash
    git clone https://github.com/aydinmetee/fintech-transaction-processor.git
    cd fintech-transaction-processor
    ```

2.  Build the project:
    ```bash
    mvn clean install
    ```

3.  Run the application:
    ```bash
    mvn spring-boot:run
    ```

## 📖 API Documentation

The project includes fully integrated OpenAPI (Swagger) documentation. Once the application is running, you can access the interactive API interface at:

👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

### Core Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/accounts` | Create a new bank account |
| `GET` | `/api/v1/accounts/{id}` | Retrieve account details |
| `POST` | `/api/v1/transactions/transfer` | Execute a money transfer (supports Cross-Currency) |


