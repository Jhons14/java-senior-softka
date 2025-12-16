package com.global66.cliente.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.global66.cliente.entity.Cliente;
import com.global66.cliente.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Cliente Integration Tests")
class ClienteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Cliente testCliente;

    @BeforeEach
    void setUp() {
        clienteRepository.deleteAll();
        
        testCliente = new Cliente(
            "Juan Test",
            "Masculino",
            30,
            "1122334455",
            "Av Test 123",
            "0987654321",
            "TEST001",
            "testpass",
            true
        );
    }

    @Test
    @DisplayName("Should get all clientes")
    void shouldGetAllClientes() throws Exception {
        clienteRepository.save(testCliente);

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre", is("Juan Test")))
                .andExpect(jsonPath("$[0].clienteId", is("TEST001")));
    }

    @Test
    @DisplayName("Should get cliente by id")
    void shouldGetClienteById() throws Exception {
        Cliente savedCliente = clienteRepository.save(testCliente);

        mockMvc.perform(get("/clientes/{id}", savedCliente.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.nombre", is("Juan Test")))
                .andExpect(jsonPath("$.clienteId", is("TEST001")));
    }

    @Test
    @DisplayName("Should return 404 when cliente not found")
    void shouldReturn404WhenClienteNotFound() throws Exception {
        mockMvc.perform(get("/clientes/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should create new cliente")
    void shouldCreateNewCliente() throws Exception {
        String clienteJson = objectMapper.writeValueAsString(testCliente);

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.nombre", is("Juan Test")))
                .andExpect(jsonPath("$.clienteId", is("TEST001")));

        assertEquals(1, clienteRepository.count());
    }

    @Test
    @DisplayName("Should return 400 when creating cliente with duplicate clienteId")
    void shouldReturn400WhenCreatingClienteWithDuplicateClienteId() throws Exception {
        clienteRepository.save(testCliente);
        
        Cliente duplicateCliente = new Cliente(
            "Otro Cliente",
            "Femenino",
            25,
            "9988776655",
            "Otra Direccion",
            "0123456789",
            "TEST001", // Same clienteId
            "otherpass",
            true
        );

        String clienteJson = objectMapper.writeValueAsString(duplicateCliente);

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Ya existe un cliente con el ID")));
    }

    @Test
    @DisplayName("Should update existing cliente")
    void shouldUpdateExistingCliente() throws Exception {
        Cliente savedCliente = clienteRepository.save(testCliente);
        
        savedCliente.setNombre("Juan Updated");
        savedCliente.setEdad(35);
        
        String clienteJson = objectMapper.writeValueAsString(savedCliente);

        mockMvc.perform(put("/clientes/{id}", savedCliente.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.nombre", is("Juan Updated")))
                .andExpect(jsonPath("$.edad", is(35)));
    }

    @Test
    @DisplayName("Should return 404 when updating non-existing cliente")
    void shouldReturn404WhenUpdatingNonExistingCliente() throws Exception {
        String clienteJson = objectMapper.writeValueAsString(testCliente);

        mockMvc.perform(put("/clientes/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(clienteJson))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should delete existing cliente")
    void shouldDeleteExistingCliente() throws Exception {
        Cliente savedCliente = clienteRepository.save(testCliente);

        mockMvc.perform(delete("/clientes/{id}", savedCliente.getId()))
                .andExpect(status().isNoContent());

        assertEquals(0, clienteRepository.count());
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existing cliente")
    void shouldReturn404WhenDeletingNonExistingCliente() throws Exception {
        mockMvc.perform(delete("/clientes/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get cliente by clienteId")
    void shouldGetClienteByClienteId() throws Exception {
        clienteRepository.save(testCliente);

        mockMvc.perform(get("/clientes/clienteId/{clienteId}", "TEST001"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.nombre", is("Juan Test")))
                .andExpect(jsonPath("$.clienteId", is("TEST001")));
    }
}