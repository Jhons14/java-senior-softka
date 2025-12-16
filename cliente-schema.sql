-- CLIENTE SERVICE SCHEMA (cliente_db)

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

-- Insert sample data
INSERT INTO persona (nombre, genero, edad, identificacion, direccion, telefono) VALUES
('Jose Lema', 'Masculino', 30, '1234567890', 'Otavalo sn y principal', '098254785'),
('Marianela Montalvo', 'Femenino', 28, '0987654321', 'Amazonas y NNUU', '097548965'),
('Juan Osorio', 'Masculino', 35, '1122334455', '13 junio y Equinoccial', '098874587');

-- Insert clientes (using persona IDs)
INSERT INTO cliente (persona_id, cliente_id, contrasena, estado) VALUES
((SELECT id FROM persona WHERE identificacion = '1234567890'), 'CLI001', '1234', true),
((SELECT id FROM persona WHERE identificacion = '0987654321'), 'CLI002', '5678', true),
((SELECT id FROM persona WHERE identificacion = '1122334455'), 'CLI003', '1245', true);