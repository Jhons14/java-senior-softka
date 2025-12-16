package com.global66.cliente.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente(
            "Jose Lema",
            "Masculino", 
            30,
            "1234567890",
            "Otavalo sn y principal",
            "098254785",
            "CLI001",
            "1234",
            true
        );
    }

    @Test
    void testClienteCreation() {
        assertNotNull(cliente);
        assertEquals("Jose Lema", cliente.getNombre());
        assertEquals("Masculino", cliente.getGenero());
        assertEquals(30, cliente.getEdad());
        assertEquals("1234567890", cliente.getIdentificacion());
        assertEquals("Otavalo sn y principal", cliente.getDireccion());
        assertEquals("098254785", cliente.getTelefono());
        assertEquals("CLI001", cliente.getClienteId());
        assertEquals("1234", cliente.getContrasena());
        assertTrue(cliente.getEstado());
    }

    @Test
    void testClienteInheritance() {
        assertTrue(cliente instanceof Persona);
        assertTrue(cliente instanceof Cliente);
    }

    @Test
    void testClienteSettersAndGetters() {
        cliente.setClienteId("CLI002");
        cliente.setContrasena("newpass");
        cliente.setEstado(false);

        assertEquals("CLI002", cliente.getClienteId());
        assertEquals("newpass", cliente.getContrasena());
        assertFalse(cliente.getEstado());
    }

    @Test
    void testPersonaPropertiesInheritance() {
        cliente.setNombre("Maria Montalvo");
        cliente.setGenero("Femenino");
        cliente.setEdad(25);

        assertEquals("Maria Montalvo", cliente.getNombre());
        assertEquals("Femenino", cliente.getGenero());
        assertEquals(25, cliente.getEdad());
    }
}