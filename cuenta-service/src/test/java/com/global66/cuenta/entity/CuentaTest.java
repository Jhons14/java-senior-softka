package com.global66.cuenta.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

class CuentaTest {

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
    }

    @Test
    void testCuentaCreation() {
        assertNotNull(cuenta);
        assertEquals("478758", cuenta.getNumeroCuenta());
        assertEquals("Ahorro", cuenta.getTipoCuenta());
        assertEquals(new BigDecimal("2000.00"), cuenta.getSaldoInicial());
        assertTrue(cuenta.getEstado());
        assertEquals("CLI001", cuenta.getClienteId());
    }

    @Test
    void testSaldoDisponibleWithoutMovimientos() {
        assertEquals(new BigDecimal("2000.00"), cuenta.getSaldoDisponible());
    }

    @Test
    void testSaldoDisponibleWithMovimientos() {
        Movimiento movimiento = new Movimiento(
            LocalDateTime.now(),
            "Retiro",
            new BigDecimal("-575.00"),
            new BigDecimal("1425.00"),
            cuenta
        );
        
        cuenta.getMovimientos().add(movimiento);
        assertEquals(new BigDecimal("1425.00"), cuenta.getSaldoDisponible());
    }

    @Test
    void testCuentaSettersAndGetters() {
        cuenta.setNumeroCuenta("123456");
        cuenta.setTipoCuenta("Corriente");
        cuenta.setSaldoInicial(new BigDecimal("1000.00"));
        cuenta.setEstado(false);
        cuenta.setClienteId("CLI002");

        assertEquals("123456", cuenta.getNumeroCuenta());
        assertEquals("Corriente", cuenta.getTipoCuenta());
        assertEquals(new BigDecimal("1000.00"), cuenta.getSaldoInicial());
        assertFalse(cuenta.getEstado());
        assertEquals("CLI002", cuenta.getClienteId());
    }

    @Test
    void testMovimientosList() {
        assertNotNull(cuenta.getMovimientos());
        assertTrue(cuenta.getMovimientos().isEmpty());
        
        cuenta.setMovimientos(new ArrayList<>());
        assertTrue(cuenta.getMovimientos().isEmpty());
    }
}