# Global66 Banking Microservices - Technical Test 2023

## 📋 Project Overview

Senior-level microservices technical test implementing a banking system with complete CRUD operations, transaction processing, and account management. Built with Spring Boot, PostgreSQL, RabbitMQ, and deployed using Docker containers.

### 🏗 Architecture

**Microservices:**
- **cliente-service** (Port 8081): Manages Persona and Cliente entities
- **cuenta-service** (Port 8082): Manages Cuenta and Movimiento entities

**Infrastructure:**
- **PostgreSQL**: Separate databases for each service
- **RabbitMQ**: Asynchronous communication between microservices
- **Docker**: Containerized deployment

## 🚀 Quick Start

### Prerequisites
- Docker and Docker Compose installed
- Git

### Running the Application

1. **Clone the repository:**
```bash
git clone <repository-url>
cd java-senior-global66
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
- Cliente Service: http://localhost:8081
- Cuenta Service: http://localhost:8082
- RabbitMQ Management: http://localhost:15672 (guest/guest)

### Database Setup

The application automatically:
- Creates PostgreSQL databases (`cliente_db`, `cuenta_db`)
- Initializes schema and sample data from `BaseDatos.sql`
- Sets up RabbitMQ queues and exchanges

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
docker exec postgres-global66 psql -U postgres -c "\l"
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