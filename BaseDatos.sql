-- =======================================================================================
-- GLOBAL66 MICROSERVICES DATABASE SETUP
-- Technical Test - Senior Java Developer
-- =======================================================================================

-- =======================================================================================
-- DATABASE CREATION (handled by 01-create-databases.sql)
-- =======================================================================================

-- Databases already created by initialization script

-- =======================================================================================
-- CLIENTE SERVICE SCHEMA (cliente_db)
-- =======================================================================================

\c cliente_db;

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS cliente CASCADE;
DROP TABLE IF EXISTS persona CASCADE;

-- Create persona table (base entity)
CREATE TABLE persona (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    genero VARCHAR(10) NOT NULL,
    edad INTEGER NOT NULL,
    identificacion VARCHAR(20) NOT NULL UNIQUE,
    direccion VARCHAR(200) NOT NULL,
    telefono VARCHAR(15) NOT NULL
);

-- Create cliente table (inherits from persona)
CREATE TABLE cliente (
    persona_id BIGINT PRIMARY KEY,
    cliente_id VARCHAR(20) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    estado BOOLEAN NOT NULL,
    CONSTRAINT fk_cliente_persona FOREIGN KEY (persona_id) REFERENCES persona(id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX idx_persona_identificacion ON persona(identificacion);
CREATE INDEX idx_cliente_cliente_id ON cliente(cliente_id);
CREATE INDEX idx_cliente_estado ON cliente(estado);

-- =======================================================================================
-- CUENTA SERVICE SCHEMA (cuenta_db)
-- =======================================================================================

\c cuenta_db;

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS movimiento CASCADE;
DROP TABLE IF EXISTS cuenta CASCADE;

-- Create cuenta table
CREATE TABLE cuenta (
    id BIGSERIAL PRIMARY KEY,
    numero_cuenta VARCHAR(20) NOT NULL UNIQUE,
    tipo_cuenta VARCHAR(20) NOT NULL,
    saldo_inicial DECIMAL(15,2) NOT NULL CHECK (saldo_inicial >= 0),
    estado BOOLEAN NOT NULL,
    cliente_id VARCHAR(20) NOT NULL
);

-- Create movimiento table
CREATE TABLE movimiento (
    id BIGSERIAL PRIMARY KEY,
    fecha TIMESTAMP NOT NULL,
    tipo_movimiento VARCHAR(20) NOT NULL,
    valor DECIMAL(15,2) NOT NULL,
    saldo DECIMAL(15,2) NOT NULL,
    cuenta_id BIGINT NOT NULL,
    CONSTRAINT fk_movimiento_cuenta FOREIGN KEY (cuenta_id) REFERENCES cuenta(id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX idx_cuenta_numero_cuenta ON cuenta(numero_cuenta);
CREATE INDEX idx_cuenta_cliente_id ON cuenta(cliente_id);
CREATE INDEX idx_cuenta_estado ON cuenta(estado);
CREATE INDEX idx_movimiento_cuenta_id ON movimiento(cuenta_id);
CREATE INDEX idx_movimiento_fecha ON movimiento(fecha);

-- =======================================================================================
-- SAMPLE DATA INSERTION (Based on PDF requirements)
-- =======================================================================================

-- =======================================================================================
-- CLIENTE SERVICE DATA
-- =======================================================================================

\c cliente_db;

-- Insert sample personas and clientes
INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono) VALUES
('Jose Lema', 'Masculino', 30, '1234567890', 'Otavalo sn y principal', '098254785'),
('Marianela Montalvo', 'Femenino', 28, '0987654321', 'Amazonas y NNUU', '097548965'),
('Juan Osorio', 'Masculino', 35, '1122334455', '13 junio y Equinoccial', '098874587');

-- Insert clientes (using persona IDs)
INSERT INTO cliente (persona_id, cliente_id, contrasena, estado) VALUES
((SELECT id FROM persona WHERE identificacion = '1234567890'), 'CLI001', '1234', true),
((SELECT id FROM persona WHERE identificacion = '0987654321'), 'CLI002', '5678', true),
((SELECT id FROM persona WHERE identificacion = '1122334455'), 'CLI003', '1245', true);

-- =======================================================================================
-- CUENTA SERVICE DATA
-- =======================================================================================

\c cuenta_db;

-- Insert sample cuentas
INSERT INTO cuenta (numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id) VALUES
('478758', 'Ahorro', 2000.00, true, 'CLI001'),
('225487', 'Corriente', 100.00, true, 'CLI002'),
('495878', 'Ahorros', 0.00, true, 'CLI003'),
('496825', 'Ahorros', 540.00, true, 'CLI002'),
('585545', 'Corriente', 1000.00, true, 'CLI001');

-- Insert sample movimientos
INSERT INTO movimiento (fecha, tipo_movimiento, valor, saldo, cuenta_id) VALUES
-- Retiro de 575 en cuenta 478758 (Jose Lema)
('2022-02-10 10:00:00', 'Retiro', -575.00, 1425.00, (SELECT id FROM cuenta WHERE numero_cuenta = '478758')),
-- Deposito de 600 en cuenta 225487 (Marianela Montalvo)
('2022-02-10 15:30:00', 'Deposito', 600.00, 700.00, (SELECT id FROM cuenta WHERE numero_cuenta = '225487')),
-- Deposito de 150 en cuenta 495878 (Juan Osorio)
('2022-02-08 09:15:00', 'Deposito', 150.00, 150.00, (SELECT id FROM cuenta WHERE numero_cuenta = '495878')),
-- Retiro de 540 en cuenta 496825 (Marianela Montalvo)
('2022-02-08 14:20:00', 'Retiro', -540.00, 0.00, (SELECT id FROM cuenta WHERE numero_cuenta = '496825'));

-- =======================================================================================
-- VERIFICATION QUERIES
-- =======================================================================================

-- Verify cliente data
\c cliente_db;
SELECT 
    p.nombre,
    p.identificacion,
    p.telefono,
    c.cliente_id,
    c.estado
FROM persona p
JOIN cliente c ON p.id = c.persona_id
ORDER BY p.nombre;

-- Verify cuenta data
\c cuenta_db;
SELECT 
    c.numero_cuenta,
    c.tipo_cuenta,
    c.saldo_inicial,
    c.estado,
    c.cliente_id,
    COUNT(m.id) as total_movimientos,
    COALESCE(
        (SELECT m2.saldo 
         FROM movimiento m2 
         WHERE m2.cuenta_id = c.id 
         ORDER BY m2.fecha DESC 
         LIMIT 1), 
        c.saldo_inicial
    ) as saldo_actual
FROM cuenta c
LEFT JOIN movimiento m ON c.id = m.cuenta_id
GROUP BY c.id, c.numero_cuenta, c.tipo_cuenta, c.saldo_inicial, c.estado, c.cliente_id
ORDER BY c.cliente_id, c.numero_cuenta;

-- Verify movimientos data
SELECT 
    c.numero_cuenta,
    c.cliente_id,
    m.fecha,
    m.tipo_movimiento,
    m.valor,
    m.saldo
FROM movimiento m
JOIN cuenta c ON m.cuenta_id = c.id
ORDER BY c.cliente_id, m.fecha;

-- =======================================================================================
-- USEFUL MAINTENANCE QUERIES
-- =======================================================================================

-- Reset sequences (if needed)
-- \c cliente_db;
-- SELECT setval('persona_id_seq', 1, false);

-- \c cuenta_db;
-- SELECT setval('cuenta_id_seq', 1, false);
-- SELECT setval('movimiento_id_seq', 1, false);

-- Check database sizes
-- \c cliente_db;
-- SELECT pg_size_pretty(pg_database_size('cliente_db')) as cliente_db_size;

-- \c cuenta_db;
-- SELECT pg_size_pretty(pg_database_size('cuenta_db')) as cuenta_db_size;