# 📋 Manual Database Setup Instructions

## Step 1: Start PostgreSQL

### Option A: Using Docker
```bash
docker-compose up postgres -d
```

### Option B: Local PostgreSQL
Make sure PostgreSQL is running on port 5432 with:
- Username: `postgres`  
- Password: `1412`

## Step 2: Create Databases

```bash
psql -h localhost -p 5432 -U postgres -c "CREATE DATABASE cliente_db;"
psql -h localhost -p 5432 -U postgres -c "CREATE DATABASE cuenta_db;"
```

## Step 3: Setup cliente_db

```bash
psql -h localhost -p 5432 -U postgres -d cliente_db -f cliente-schema.sql
```

## Step 4: Setup cuenta_db

```bash
psql -h localhost -p 5432 -U postgres -d cuenta_db -f cuenta-schema.sql
```

## Step 5: Verify Setup

**Check cliente_db:**
```bash
psql -h localhost -p 5432 -U postgres -d cliente_db -c "
SELECT p.nombre, c.cliente_id, c.estado 
FROM persona p 
JOIN cliente c ON p.id = c.persona_id;"
```

**Check cuenta_db:**
```bash
psql -h localhost -p 5432 -U postgres -d cuenta_db -c "
SELECT numero_cuenta, tipo_cuenta, saldo_inicial, cliente_id 
FROM cuenta;"
```

## Step 6: Test Applications

**Terminal 1:**
```bash
cd cliente-service
./mvnw spring-boot:run
```

**Terminal 2:**
```bash
cd cuenta-service  
./mvnw spring-boot:run
```

## Expected Results:

- `cliente-service` should start on port **8081**
- `cuenta-service` should start on port **8082**  
- No database connection errors
- JPA should show table creation logs

## Troubleshooting:

1. **Database doesn't exist error**: Run Step 2 again
2. **Connection refused**: Check PostgreSQL is running on port 5432
3. **Authentication failed**: Verify password is `1412`
4. **Permission denied**: Make sure postgres user has createdb permissions