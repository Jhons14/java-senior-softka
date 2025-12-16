package com.global66.cliente.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cliente Entity Unit Tests")
class ClienteTest {

    private Validator validator;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        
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
    @DisplayName("Should create cliente with valid data")
    void testClienteCreation() {
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertTrue(violations.isEmpty(), "Cliente with valid data should have no validation errors");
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
    @DisplayName("Should inherit from Persona class")
    void testClienteInheritance() {
        assertTrue(cliente instanceof Persona);
        assertTrue(cliente instanceof Cliente);
    }

    @Test
    @DisplayName("Should update cliente properties correctly")
    void testClienteSettersAndGetters() {
        cliente.setClienteId("CLI002");
        cliente.setContrasena("newpass");
        cliente.setEstado(false);

        assertEquals("CLI002", cliente.getClienteId());
        assertEquals("newpass", cliente.getContrasena());
        assertFalse(cliente.getEstado());
    }

    @Test
    @DisplayName("Should update inherited Persona properties")
    void testPersonaPropertiesInheritance() {
        cliente.setNombre("Maria Montalvo");
        cliente.setGenero("Femenino");
        cliente.setEdad(25);

        assertEquals("Maria Montalvo", cliente.getNombre());
        assertEquals("Femenino", cliente.getGenero());
        assertEquals(25, cliente.getEdad());
    }

    @Test
    @DisplayName("Should fail validation when clienteId is blank")
    void shouldFailValidationWhenClienteIdIsBlank() {
        cliente.setClienteId("");
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("ClienteId es requerido")));
    }

    @Test
    @DisplayName("Should fail validation when clienteId is null")
    void shouldFailValidationWhenClienteIdIsNull() {
        cliente.setClienteId(null);
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("ClienteId es requerido")));
    }

    @Test
    @DisplayName("Should fail validation when contrasena is blank")
    void shouldFailValidationWhenContrasenaIsBlank() {
        cliente.setContrasena("");
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Contraseña es requerida")));
    }

    @Test
    @DisplayName("Should fail validation when estado is null")
    void shouldFailValidationWhenEstadoIsNull() {
        cliente.setEstado(null);
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Estado es requerido")));
    }

    @Test
    @DisplayName("Should fail validation when inherited nombre is blank")
    void shouldFailValidationWhenNombreIsBlank() {
        cliente.setNombre("");
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Nombre es requerido")));
    }

    @Test
    @DisplayName("Should fail validation when inherited identificacion is blank")
    void shouldFailValidationWhenIdentificacionIsBlank() {
        cliente.setIdentificacion("");
        
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getMessage().equals("Identificación es requerida")));
    }

    @Test
    @DisplayName("Should create cliente with default constructor")
    void shouldCreateClienteWithDefaultConstructor() {
        Cliente emptyCliente = new Cliente();
        assertNotNull(emptyCliente);
        assertNull(emptyCliente.getClienteId());
        assertNull(emptyCliente.getContrasena());
        assertNull(emptyCliente.getEstado());
    }
}