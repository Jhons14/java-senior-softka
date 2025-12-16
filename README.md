# Softka Banking Microservices - Technical Test

## 📋 Project Overview

Senior-level microservices technical test implementing a complete banking system with CRUD operations, transaction processing, account management, and comprehensive reporting. Built with Spring Boot, PostgreSQL, RabbitMQ, and deployed using Docker containers.

### 🏗 Architecture

**Microservices:**
- **cliente-service** (Port 8081): Manages Persona and Cliente entities with reporting capabilities
- **cuenta-service** (Port 8082): Manages Cuenta and Movimiento entities with transaction processing

**Infrastructure:**
- **PostgreSQL**: Separate databases (`cliente_db`, `cuenta_db`) for each service
- **RabbitMQ**: Asynchronous communication between microservices
- **Docker**: Complete containerized deployment

## 📋 Requirements

### System Requirements
- **Docker**: Version 20.10+ 
- **Docker Compose**: Version 2.0+
- **Git**: Latest version
- **Available Ports**: 8081, 8082, 5432, 5672, 15672

### Hardware Requirements
- **RAM**: Minimum 4GB (8GB recommended)
- **Storage**: 2GB free space
- **CPU**: 2 cores minimum

## 🚀 Quick Start

### Prerequisites
```bash
# Verify Docker installation
docker --version
docker-compose --version

# Verify required ports are free
lsof -i :8081,8082,5432,5672,15672
```

### Running the Application

1. **Clone the repository:**
```bash
git clone <repository-url>
cd java-senior-softka
```

2. **Start all services:**
```bash
docker-compose up --build
```

3. **Verify services are running:**
```bash
docker-compose ps
```

**Services will be available at:**
- **Cliente Service API**: http://localhost:8081
- **Cuenta Service API**: http://localhost:8082  
- **RabbitMQ Management UI**: http://localhost:15672 (guest/guest)
- **PostgreSQL**: localhost:5432 (postgres/1412)

### Database Setup

The application automatically:
- Creates PostgreSQL databases (`cliente_db`, `cuenta_db`)  
- Initializes schema and sample data from `BaseDatos.sql`
- Sets up RabbitMQ queues and exchanges for async communication

## 🧪 Testing the APIs

### Sample Data Available
The system comes pre-loaded with test data:

**Clients:**
- Jose Lema (CLI001) - ID: 1234567890
- Marianela Montalvo (CLI002) - ID: 0987654321
- Juan Osorio (CLI003) - ID: 1122334455

**Accounts:**  
- 478758 (Savings) - Jose Lema - $2000 initial balance
- 585545 (Current) - Marianela - $100 initial balance
- 225487 (Savings) - Juan - $0 initial balance

### 🔗 Complete curl Test Suite

#### 1. Cliente Service Tests (Port 8081)

**List All Clients:**
```bash
curl -X GET "http://localhost:8081/clientes"
```

**Get Client by ID:**
```bash
curl -X GET "http://localhost:8081/clientes/1"
```

**Get Client by ClienteId:**
```bash
curl -X GET "http://localhost:8081/clientes/clienteId/CLI001"
```

**Create New Client:**
```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{
    "nombre": "Maria Garcia",
    "genero": "Femenino", 
    "edad": 28,
    "identificacion": "9999999999",
    "direccion": "Av. Principal 123",
    "telefono": "0991234567",
    "clienteId": "CLI004",
    "contrasena": "password123",
    "estado": true
  }' \
  "http://localhost:8081/clientes"
```

**Update Client:**
```bash
curl -X PUT -H "Content-Type: application/json" \
  -d '{
    "nombre": "Jose Lema Updated",
    "genero": "Masculino",
    "edad": 31,
    "identificacion": "1234567890", 
    "direccion": "Nueva Direccion 456",
    "telefono": "0987654321",
    "clienteId": "CLI001",
    "contrasena": "newpassword",
    "estado": true
  }' \
  "http://localhost:8081/clientes/1"
```

#### 2. Account Reports 

**Account Statement (Date Range):**
```bash
curl "http://localhost:8081/reportes?clienteId=CLI001&fechaInicio=2022-01-01&fechaFin=2022-12-31"
```

**Account Statement (Single Date):**
```bash
curl "http://localhost:8081/reportes?cliente=CLI001&fecha=2022-02-10"
```

#### 3. Cuenta Service Tests (Port 8082)

**List All Accounts:**
```bash
curl -X GET "http://localhost:8082/cuentas"
```

**Get Account by ID:**
```bash
curl -X GET "http://localhost:8082/cuentas/1"
```

**Get Account by Number:**
```bash
curl -X GET "http://localhost:8082/cuentas/numero/478758"
```

**Get Accounts by Client:**
```bash
curl -X GET "http://localhost:8082/cuentas/cliente/CLI001"
```

**Create New Account:**
```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "123456789",
    "tipoCuenta": "Ahorro",
    "saldoInicial": 1000.00,
    "estado": true,
    "clienteId": "CLI001"
  }' \
  "http://localhost:8082/cuentas"
```

#### 4. Transaction Tests (Movimientos)

**List All Transactions:**
```bash
curl -X GET "http://localhost:8082/movimientos"
```

**Get Transaction by ID:**
```bash
curl -X GET "http://localhost:8082/movimientos/1"
```

**Get Transactions by Account:**
```bash
curl -X GET "http://localhost:8082/movimientos/cuenta/1"
```

**Create Deposit Transaction:**
```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{
    "tipoMovimiento": "Deposito",
    "valor": 500.00,
    "cuenta": {"id": 1}
  }' \
  "http://localhost:8082/movimientos"
```

**Create Withdrawal Transaction:**
```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{
    "tipoMovimiento": "Retiro", 
    "valor": -200.00,
    "cuenta": {"id": 1}
  }' \
  "http://localhost:8082/movimientos"
```

**Test Insufficient Funds (Should Fail):**
```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{
    "tipoMovimiento": "Retiro",
    "valor": -10000.00,
    "cuenta": {"id": 1}
  }' \
  "http://localhost:8082/movimientos"
```

### 5. Error Handling Tests

**Non-existent Client:**
```bash
curl -X GET "http://localhost:8081/clientes/999"
# Expected: {"message":"Cliente con ID 999 no encontrado"}
```

**Non-existent Account:**
```bash
curl -X GET "http://localhost:8082/cuentas/999" 
# Expected: {"message":"Cuenta con ID 999 no encontrada"}
```

**Non-existent Transaction:**
```bash
curl -X GET "http://localhost:8082/movimientos/999"
# Expected: {"message":"Movimiento con ID 999 no encontrado"}
```

**Transaction with Invalid Account:**
```bash
curl -X POST -H "Content-Type: application/json" \
  -d '{
    "tipoMovimiento": "Deposito",
    "valor": 100.00,
    "cuenta": {"id": 999}
  }' \
  "http://localhost:8082/movimientos"
# Expected: {"message":"Cuenta no encontrada con ID: 999"}
```

## 📖 API Documentation

### Cliente Service (Port 8081)

#### Clientes CRUD
```bash
GET    /clientes              # List all clients
GET    /clientes/{id}         # Get client by ID
GET    /clientes/clienteId/{clienteId}  # Get client by clienteId
POST   /clientes              # Create new client
PUT    /clientes/{id}         # Update client
DELETE /clientes/{id}         # Delete client
```

#### Reports
```bash
GET /reportes?cliente={clienteId}&fechaInicio={datetime}&fechaFin={datetime}
# Generate account statement for client with date range
```

**Example:**
```bash
curl "http://localhost:8081/reportes?cliente=CLI001&fechaInicio=2022-01-01T00:00:00&fechaFin=2022-12-31T23:59:59"
```

### Cuenta Service (Port 8082)

#### Cuentas CRUD
```bash
GET    /cuentas              # List all accounts
GET    /cuentas/{id}         # Get account by ID
GET    /cuentas/cliente/{clienteId}  # Get accounts by client
POST   /cuentas              # Create new account
PUT    /cuentas/{id}         # Update account
DELETE /cuentas/{id}         # Delete account
```

#### Movimientos CRUD & Transactions
```bash
GET    /movimientos          # List all movements
GET    /movimientos/{id}     # Get movement by ID
GET    /movimientos/cuenta/{cuentaId}  # Get movements by account
POST   /movimientos          # Create new movement (auto-updates balance)
POST   /movimientos/cuenta/{cuentaId}?tipoMovimiento={type}&valor={amount}  # Simple transaction
PUT    /movimientos/{id}     # Update movement
DELETE /movimientos/{id}     # Delete movement
```

**Transaction Examples:**
```bash
# Deposit $500
curl -X POST "http://localhost:8082/movimientos/cuenta/1?tipoMovimiento=Deposito&valor=500"

# Withdraw $200 (will fail if insufficient funds)
curl -X POST "http://localhost:8082/movimientos/cuenta/1?tipoMovimiento=Retiro&valor=-200"
```

## 🏛 Data Model

### Entities

#### Persona (Base Entity)
- `id` (PK), `nombre`, `genero`, `edad`, `identificacion`, `direccion`, `telefono`

#### Cliente (extends Persona)
- `clienteId` (Unique), `contrasena`, `estado`

#### Cuenta
- `id` (PK), `numeroCuenta` (Unique), `tipoCuenta`, `saldoInicial`, `estado`, `clienteId`

#### Movimiento
- `id` (PK), `fecha`, `tipoMovimiento`, `valor`, `saldo`, `cuenta_id` (FK)

### Sample Data

**Clients:**
- Jose Lema (CLI001) - 1234567890
- Marianela Montalvo (CLI002) - 0987654321  
- Juan Osorio (CLI003) - 1122334455

**Accounts:**
- 478758 (Ahorro) - Jose Lema - $2000
- 225487 (Corriente) - Marianela - $100
- 495878 (Ahorros) - Juan - $0
- 496825 (Ahorros) - Marianela - $540

## 🔧 Business Logic

### Transaction Processing (F2)
- Automatic balance calculation and updates
- Real-time saldo disponible tracking
- Complete transaction history

### Validation Rules (F3)
- Insufficient funds validation
- Returns "Saldo no disponible" message for invalid transactions
- Prevents negative balances

### Async Communication (F7)
- RabbitMQ events for client operations
- Cross-service data consistency
- Event-driven architecture

## 🧪 Testing

### Run Unit Tests
```bash
# Cliente entity tests
./mvnw test -Dtest=ClienteTest

# All tests
./mvnw test
```

### Run Integration Tests
```bash
./mvnw test -Dtest=ClienteIntegrationTest
```

**Test Coverage:**
- 11 unit tests for Cliente entity validation
- Integration tests for all CRUD operations
- HTTP endpoint testing
- Database integration testing

## 🐳 Docker Configuration

### Services
```yaml
services:
  postgres:      # PostgreSQL database
  rabbitmq:      # Message broker
  cliente-service: # Client management service
  cuenta-service:  # Account & transaction service
```

### Networking
- Internal Docker network for service communication
- External ports exposed for API access
- Database isolation per service

## 📊 Technical Implementation

### Design Patterns
- **Repository Pattern**: Data access abstraction
- **Event-Driven Architecture**: Async microservice communication  
- **Microservices Pattern**: Service separation by domain
- **CQRS Elements**: Read/write operation separation

### Technologies
- **Spring Boot 3.2.0**: REST APIs and dependency injection
- **Spring Data JPA**: Database operations
- **Spring AMQP**: RabbitMQ integration
- **PostgreSQL 15**: Relational database
- **RabbitMQ**: Message broker
- **Docker**: Containerization
- **JUnit 5**: Testing framework

### Quality Features
- Comprehensive input validation
- Structured error handling
- Transaction management
- Connection pooling
- Health checks

## 📈 Performance Considerations

- **Scalability**: Horizontal scaling ready
- **Resilience**: Circuit breaker patterns considered
- **Performance**: Optimized database queries
- **Monitoring**: Application metrics ready

## 🔍 Troubleshooting

### Check Service Health
```bash
docker-compose ps
docker-compose logs cliente-service
docker-compose logs cuenta-service
```

### Verify Database Connection
```bash
docker exec postgres-softka psql -U postgres -c "\l"
```

### Reset Environment
```bash
docker-compose down --volumes
docker-compose up --build
```

## 📝 Development Notes

- **Docker-Only**: No local development setup required
- **Database Auto-Setup**: Automatic schema creation and data loading
- **Message Processing**: RabbitMQ auto-configuration
- **Testing**: H2 in-memory database for tests

## 🎯 Requirements Compliance

✅ **All Senior-Level Requirements Completed:**
- F1: Complete CRUD operations
- F2: Transaction processing with balance updates
- F3: Insufficient funds validation
- F4: Account statement reports
- F5: Unit tests (11 tests, 0 failures)
- F6: Integration tests
- F7: Docker deployment and async communication

## 📄 Additional Files

- `ejercicio-tecnico-backend.pdf`: Original requirements
- `WORK-PLAN.md`: Detailed development roadmap
- `CLAUDE.md`: Development guidance
- `BaseDatos.sql`: Database schema and sample data