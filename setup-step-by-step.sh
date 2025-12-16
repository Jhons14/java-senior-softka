#!/bin/bash

echo "==================================="
echo "Global66 Database Setup - Step by Step"
echo "==================================="

# Function to check if PostgreSQL is ready
check_postgres() {
    if pg_isready -h localhost -p 5432 -U postgres > /dev/null 2>&1; then
        return 0
    else
        return 1
    fi
}

# Check if PostgreSQL is running
echo "🔍 Checking PostgreSQL connection..."
if ! check_postgres; then
    echo "❌ PostgreSQL is not running or not accessible on localhost:5432"
    echo ""
    echo "📋 Setup options:"
    echo "1. Start with Docker: docker-compose up postgres -d"
    echo "2. Start local PostgreSQL service"
    echo "3. Check if PostgreSQL is running on a different port"
    echo ""
    read -p "Do you want to continue anyway? (y/N): " continue_setup
    if [[ $continue_setup != "y" && $continue_setup != "Y" ]]; then
        exit 1
    fi
fi

echo "✅ PostgreSQL connection available"

# Step 1: Create databases
echo ""
echo "📝 Step 1: Creating databases..."
if psql -h localhost -p 5432 -U postgres -f create-databases.sql; then
    echo "✅ Databases created successfully"
else
    echo "⚠️  Database creation failed (they might already exist)"
fi

# Step 2: Setup cliente_db
echo ""
echo "📝 Step 2: Setting up cliente_db schema..."
if psql -h localhost -p 5432 -U postgres -d cliente_db -f cliente-schema.sql; then
    echo "✅ cliente_db setup completed"
else
    echo "❌ cliente_db setup failed"
    exit 1
fi

# Step 3: Setup cuenta_db
echo ""
echo "📝 Step 3: Setting up cuenta_db schema..."
if psql -h localhost -p 5432 -U postgres -d cuenta_db -f cuenta-schema.sql; then
    echo "✅ cuenta_db setup completed"
else
    echo "❌ cuenta_db setup failed"
    exit 1
fi

# Verification
echo ""
echo "🔍 Verification:"
echo "📊 Checking cliente_db..."
psql -h localhost -p 5432 -U postgres -d cliente_db -c "SELECT COUNT(*) as personas FROM persona; SELECT COUNT(*) as clientes FROM cliente;"

echo ""
echo "📊 Checking cuenta_db..."
psql -h localhost -p 5432 -U postgres -d cuenta_db -c "SELECT COUNT(*) as cuentas FROM cuenta; SELECT COUNT(*) as movimientos FROM movimiento;"

echo ""
echo "✅ Database setup completed successfully!"
echo ""
echo "🚀 Ready to test applications:"
echo "  cd cliente-service && ./mvnw spring-boot:run"
echo "  cd cuenta-service && ./mvnw spring-boot:run"