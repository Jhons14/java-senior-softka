package com.global66.cuenta.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

class MovimientoTest {

    private Movimiento movimiento;
    private Cuenta cuenta;

    @BeforeEach
    void setUp() {
        cuenta = new Cuenta(
            "478758",
            "Ahorro",
            new BigDecimal("2000.00"),
            true,
            "CLI001"
        );

        movimiento = new Movimiento(
            LocalDateTime.of(2022, 2, 10, 10, 0),
            "Retiro",
            new BigDecimal("-575.00"),
            new BigDecimal("1425.00"),
            cuenta
        );
    }

    @Test
    void testMovimientoCreation() {
        assertNotNull(movimiento);
        assertEquals(LocalDateTime.of(2022, 2, 10, 10, 0), movimiento.getFecha());
        assertEquals("Retiro", movimiento.getTipoMovimiento());
        assertEquals(new BigDecimal("-575.00"), movimiento.getValor());
        assertEquals(new BigDecimal("1425.00"), movimiento.getSaldo());
        assertEquals(cuenta, movimiento.getCuenta());
    }

    @Test
    void testMovimientoSettersAndGetters() {
        LocalDateTime newFecha = LocalDateTime.of(2022, 2, 11, 15, 30);
        movimiento.setFecha(newFecha);
        movimiento.setTipoMovimiento("Deposito");
        movimiento.setValor(new BigDecimal("600.00"));
        movimiento.setSaldo(new BigDecimal("2025.00"));

        assertEquals(newFecha, movimiento.getFecha());
        assertEquals("Deposito", movimiento.getTipoMovimiento());
        assertEquals(new BigDecimal("600.00"), movimiento.getValor());
        assertEquals(new BigDecimal("2025.00"), movimiento.getSaldo());
    }

    @Test
    void testMovimientoPositiveValue() {
        Movimiento deposito = new Movimiento(
            LocalDateTime.now(),
            "Deposito",
            new BigDecimal("600.00"),
            new BigDecimal("2600.00"),
            cuenta
        );

        assertTrue(deposito.getValor().compareTo(BigDecimal.ZERO) > 0);
        assertEquals("Deposito", deposito.getTipoMovimiento());
    }

    @Test
    void testMovimientoNegativeValue() {
        assertTrue(movimiento.getValor().compareTo(BigDecimal.ZERO) < 0);
        assertEquals("Retiro", movimiento.getTipoMovimiento());
    }

    @Test
    void testCuentaRelation() {
        assertNotNull(movimiento.getCuenta());
        assertEquals("478758", movimiento.getCuenta().getNumeroCuenta());
        assertEquals("CLI001", movimiento.getCuenta().getClienteId());
    }
}