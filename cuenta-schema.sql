-- CUENTA SERVICE SCHEMA (cuenta_db)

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