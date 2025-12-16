#!/bin/bash

echo "==================================="
echo "Global66 Database Setup Script"
echo "==================================="

# Check if PostgreSQL is running
if ! pg_isready -h localhost -p 5432 > /dev/null 2>&1; then
    echo "❌ PostgreSQL is not running on localhost:5432"
    echo "Please start PostgreSQL first:"
    echo "  - Using Docker: docker-compose up postgres -d"
    echo "  - Using local installation: sudo service postgresql start"
    exit 1
fi

echo "✅ PostgreSQL is running"

# Execute the SQL script
echo "🚀 Setting up databases and sample data..."
psql -h localhost -p 5432 -U postgres -f BaseDatos.sql

if [ $? -eq 0 ]; then
    echo "✅ Database setup completed successfully!"
    echo ""
    echo "📊 Database Summary:"
    echo "  - cliente_db: Contains persona and cliente tables"
    echo "  - cuenta_db: Contains cuenta and movimiento tables"
    echo ""
    echo "🔧 Ready to test applications:"
    echo "  - cd cliente-service && ./mvnw spring-boot:run"
    echo "  - cd cuenta-service && ./mvnw spring-boot:run"
else
    echo "❌ Database setup failed!"
    echo "Please check the error messages above"
    exit 1
fi