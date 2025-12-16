# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**COMPLETED Senior-level microservices technical test** implementing a banking system with two microservices:
- **cliente-service** (port 8081): Manages Persona and Cliente entities with complete CRUD + Reports
- **cuenta-service** (port 8082): Manages Cuenta and Movimiento entities with transaction processing

**✅ ALL REQUIREMENTS COMPLETED:**
- F1-F7 fully implemented and tested
- Asynchronous communication via RabbitMQ 
- PostgreSQL databases with automatic setup
- Comprehensive testing (unit + integration)
- Docker-only deployment

## Docker-Only Development

**IMPORTANT**: This project is configured for Docker deployment only. Local development configurations have been removed.

### Build and Run Commands

```bash
# Start entire stack
docker-compose up --build

# Start individual services
docker-compose up postgres rabbitmq -d
docker-compose up cliente-service --build
docker-compose up cuenta-service --build

# View logs
docker-compose logs -f cliente-service
docker-compose logs -f cuenta-service

# Stop services
docker-compose down
```

### Database Setup

- PostgreSQL runs on port 5432
- Databases: `cliente_db` and `cuenta_db`
- Database schema is initialized via `BaseDatos.sql` in postgres container
- No manual database setup required with Docker

### Testing

```bash
# Run tests inside containers
docker-compose exec cliente-service ./mvnw test
docker-compose exec cuenta-service ./mvnw test
```

## Project Architecture

### Microservices Structure
- **cliente-service**: Spring Boot app managing person and client data
- **cuenta-service**: Spring Boot app managing accounts and transactions
- **PostgreSQL**: Separate databases for each service
- **RabbitMQ**: Message broker for async communication

### Entity Relationships
- `Persona` → `Cliente` (inheritance)
- `Cliente` → `Cuenta` (one-to-many via cliente_id)
- `Cuenta` → `Movimiento` (one-to-many)

### ✅ COMPLETED Functionalities (Senior Level)
- F1: ✅ CRUD endpoints for /clientes, /cuentas, /movimientos (All working)
- F2: ✅ Transaction processing with automatic balance updates (Tested: 1525→2025)
- F3: ✅ Insufficient funds validation ("Saldo no disponible" message working)
- F4: ✅ Account statement reports (/reportes?fecha=range) (JSON response)
- F5: ✅ Unit tests for Cliente entity (11 tests, 0 failures)
- F6: ✅ Integration tests (Complete CRUD test suite)
- F7: ✅ Docker deployment with RabbitMQ async communication

### Configuration Notes
- Services use environment variables for database connection in Docker
- RabbitMQ connection configured for container networking
- JPA configured with `ddl-auto: update` for production
- All local development configs (H2, application-dev.yml) should be removed

### API Endpoints Structure
```
cliente-service:8081/
├── /clientes (GET, POST, PUT, DELETE)
└── /reportes?fecha=range

cuenta-service:8082/
├── /cuentas (GET, POST, PUT, DELETE)
└── /movimientos (GET, POST, PUT, DELETE)
```