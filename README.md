# Spring State Machine Banking Transfer Demo

A comprehensive banking transfer microservice demonstrating **Spring State Machine** implementation with **Clean Architecture** patterns. This project showcases how to manage complex business workflows using state machines in a real-world banking scenario.

## Project Overview

This microservice implements a complete money transfer system with sophisticated workflow management, fraud detection, and audit capabilities. It serves as a practical example of Spring State Machine integration with modern Spring Boot applications.

### Key Features

- 🏦 **Banking Transfer Operations**: Complete P2P, card, and interbank transfers
- 🔄 **State Machine Workflow**: Multi-step transfer processing with validation, fraud checks, and payment execution
- 🛡️ **Fraud Detection**: Built-in security checks for suspicious transactions
- 📊 **Audit Trail**: Comprehensive logging of all state transitions
- 🏗️ **Clean Architecture**: Proper separation of domain, application, and infrastructure layers
- 💾 **PostgreSQL Integration**: Persistent storage with JPA/Hibernate
- 🔍 **API Documentation**: Interactive Swagger UI for testing endpoints

## Transfer States and Flow

The system implements a sophisticated state machine with the following workflow:

```
CREATED → VALIDATION → FRAUD_CHECK → PROCESSING → COMPLETED
    ↓           ↓            ↓             ↓
  CANCELLED   CANCELLED    CANCELLED    FAILED
```

### State Descriptions

| State | Description | Validation Rules |
|-------|-------------|------------------|
| **CREATED** | Initial state after transfer creation | Basic data validation |
| **VALIDATION** | Data validation phase | Amount > 0, valid accounts, sufficient description |
| **FRAUD_CHECK** | Fraud detection phase | Balance check, blacklist validation, time restrictions |
| **PROCESSING** | Payment execution phase | Actual money transfer between accounts |
| **COMPLETED** | Successfully processed | Transfer completed successfully |
| **FAILED** | Processing failed | Error occurred during processing |
| **CANCELLED** | Transfer cancelled | User or system cancellation |

### Business Rules

- **Transfer Types with Limits**:
  - P2P (Person-to-Person): up to 100,000 UAH
  - CARD_TRANSFER (External bank): up to 50,000 UAH
  - INTERBANK: up to 1,000,000 UAH

- **Fraud Detection**:
  - Blacklisted accounts check
  - High-risk amounts (> 500,000 UAH)
  - Night-time restrictions (23:00 - 06:00)

- **Account Types**:
  - Ukrainian cards: 4149* or 5168* prefixes
  - IBAN accounts: UA* format

## API Endpoints

### Transfer Management

#### Create Transfer
```http
POST /api/transfers
Content-Type: application/json

{
  "fromAccountNumber": "4149123456789012",
  "fromAccountType": "CARD",
  "toAccountNumber": "5168987654321098",
  "toAccountType": "CARD",
  "amount": 1000.00,
  "currency": "UAH",
  "description": "Payment for services",
  "transferType": "P2P"
}
```

#### Get Transfer Status
```http
GET /api/transfers/{transferId}
```

#### Trigger State Transitions
```http
POST /api/transfers/{transferId}/validate    # CREATED → VALIDATION
POST /api/transfers/{transferId}/fraud-check # VALIDATION → FRAUD_CHECK  
POST /api/transfers/{transferId}/process     # FRAUD_CHECK → PROCESSING
POST /api/transfers/{transferId}/complete    # PROCESSING → COMPLETED
POST /api/transfers/{transferId}/fail        # Any state → FAILED
POST /api/transfers/{transferId}/cancel      # Early states → CANCELLED
```

### Account Management

#### Create Account
```http
POST /api/accounts
Content-Type: application/json

{
  "accountType": "CARD",
  "balance": 10000.00,
  "currency": "UAH"
}
```

#### Update Balance
```http
PUT /api/accounts/{accountId}
Content-Type: application/json

{
  "amount": 500.00,
  "currency": "UAH"
}
```

#### Get All Accounts
```http
GET /api/accounts
```

## Architecture

### Clean Architecture Layers

```
┌─────────────────────────────────────┐
│           Infrastructure            │  ← REST Controllers, JPA Entities
├─────────────────────────────────────┤
│            Application              │  ← Facades, Services, Use Cases  
├─────────────────────────────────────┤
│              Domain                 │  ← Models, Enums, Business Logic
└─────────────────────────────────────┘
```

### Key Components

- **Guards**: Business rule validation (ValidationGuard, BalanceGuard, FraudGuard)
- **Actions**: Side effects execution (PaymentAction, StateUpdateAction, AuditAction)
- **Facades**: Application service orchestration
- **Services**: Infrastructure and domain services
- **Mappers**: Anti-corruption layers between architectural boundaries

## Technology Stack

- **Java 17**
- **Spring Boot 3.5.5**
- **Spring State Machine 3.2.0**
- **PostgreSQL 14.7**
- **Spring Data JPA**
- **MapStruct 1.5.5**
- **SpringDoc OpenAPI**
- **Docker & Docker Compose**

## Running the Application

### Prerequisites
- Java 17+
- Docker and Docker Compose
- Maven 3.6+

### Quick Start

1. **Clone the repository**
```bash
git clone <repository-url>
cd spring-state-machine
```

2. **Start PostgreSQL with Docker**
```bash
docker-compose up -d
```

3. **Run the application**
```bash
mvn spring-boot:run
```

4. **Access API documentation**
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - API Docs: http://localhost:8080/v3/api-docs

### Testing the State Machine

1. **Create two accounts**:
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"accountType": "CARD", "balance": 10000.00, "currency": "UAH"}'
```

2. **Create a transfer**:
```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -d '{
    "fromAccountNumber": "4149123456789012",
    "fromAccountType": "CARD",
    "toAccountNumber": "5168987654321098", 
    "toAccountType": "CARD",
    "amount": 1000.00,
    "currency": "UAH",
    "description": "Test transfer",
    "transferType": "P2P"
  }'
```

3. **Process through state machine**:
```bash
# Validate
curl -X POST http://localhost:8080/api/transfers/{transferId}/validate

# Fraud check  
curl -X POST http://localhost:8080/api/transfers/{transferId}/fraud-check

# Process payment
curl -X POST http://localhost:8080/api/transfers/{transferId}/process

# Complete
curl -X POST http://localhost:8080/api/transfers/{transferId}/complete
```

## State Machine Testing Scenarios

### Happy Path
1. Create transfer → CREATED
2. Validate → VALIDATION (checks amount, accounts, description)
3. Fraud check → FRAUD_CHECK (checks balance, blacklist, time)
4. Process → PROCESSING (executes payment)
5. Complete → COMPLETED

### Validation Failure
- Amount ≤ 0 → Stays in CREATED
- Same from/to accounts → Stays in CREATED
- Empty description → Stays in CREATED

### Fraud Detection
- Insufficient balance → FRAUD_CHECK → FAILED
- Blacklisted account → FRAUD_CHECK → FAILED  
- Night-time high amount → FRAUD_CHECK → FAILED

### Cancellation
- From CREATED/VALIDATION/FRAUD_CHECK → CANCELLED

## Database Schema

### accounts
```sql
id              UUID PRIMARY KEY
account_number  VARCHAR(34) UNIQUE NOT NULL
account_type    VARCHAR(20) NOT NULL
balance         DECIMAL(12,2) NOT NULL DEFAULT 0
currency        VARCHAR(3) NOT NULL DEFAULT 'UAH'  
created_at      TIMESTAMP NOT NULL DEFAULT NOW()
```

### transfers
```sql
id                  UUID PRIMARY KEY
from_account_value  VARCHAR(34) NOT NULL
from_account_type   VARCHAR(20) NOT NULL
to_account_value    VARCHAR(34) NOT NULL
to_account_type     VARCHAR(20) NOT NULL
amount              DECIMAL(10,2) NOT NULL
currency            VARCHAR(3) NOT NULL
description         VARCHAR(500)
transfer_type       VARCHAR(20) NOT NULL
state               VARCHAR(20) NOT NULL DEFAULT 'CREATED'
created_at          TIMESTAMP NOT NULL DEFAULT NOW()
```

## Monitoring and Logs

The application provides comprehensive logging for state machine operations:

- **State Transitions**: All state changes with timestamps
- **Guard Evaluations**: Validation results with detailed reasons
- **Action Executions**: Payment processing and database updates
- **Error Handling**: Detailed error logging with context

Example log output:
```
2024-01-15 10:30:15.123 INFO  [TransferFacade] Creating new transfer
2024-01-15 10:30:15.145 INFO  [ValidationGuard] Checking transfer validation...
2024-01-15 10:30:15.167 INFO  [BalanceGuard] Balance check passed. Available: 10000, Required: 1000
2024-01-15 10:30:15.189 INFO  [PaymentAction] Processing payment...
2024-01-15 10:30:15.211 INFO  [StateUpdateAction] Transfer state updated to COMPLETED
```
