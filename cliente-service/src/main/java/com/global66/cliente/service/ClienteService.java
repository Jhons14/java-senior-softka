package com.global66.cliente.service;

import com.global66.cliente.entity.Cliente;
import com.global66.cliente.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private ClienteEventPublisher eventPublisher;

    public List<Cliente> findAll() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> findById(Long id) {
        return clienteRepository.findById(id);
    }

    public Optional<Cliente> findByClienteId(String clienteId) {
        return clienteRepository.findByClienteId(clienteId);
    }

    public Cliente save(Cliente cliente) {
        if (clienteRepository.existsByClienteId(cliente.getClienteId())) {
            throw new RuntimeException("Ya existe un cliente con el ID: " + cliente.getClienteId());
        }
        if (clienteRepository.existsByIdentificacion(cliente.getIdentificacion())) {
            throw new RuntimeException("Ya existe una persona con la identificación: " + cliente.getIdentificacion());
        }
        Cliente savedCliente = clienteRepository.save(cliente);
        eventPublisher.publishClienteCreated(savedCliente);
        return savedCliente;
    }

    public Cliente update(Long id, Cliente cliente) {
        Optional<Cliente> existingCliente = clienteRepository.findById(id);
        if (existingCliente.isEmpty()) {
            throw new RuntimeException("Cliente no encontrado con ID: " + id);
        }

        Cliente clienteToUpdate = existingCliente.get();
        
        if (!clienteToUpdate.getClienteId().equals(cliente.getClienteId()) && 
            clienteRepository.existsByClienteId(cliente.getClienteId())) {
            throw new RuntimeException("Ya existe un cliente con el ID: " + cliente.getClienteId());
        }
        
        if (!clienteToUpdate.getIdentificacion().equals(cliente.getIdentificacion()) && 
            clienteRepository.existsByIdentificacion(cliente.getIdentificacion())) {
            throw new RuntimeException("Ya existe una persona con la identificación: " + cliente.getIdentificacion());
        }

        clienteToUpdate.setNombre(cliente.getNombre());
        clienteToUpdate.setGenero(cliente.getGenero());
        clienteToUpdate.setEdad(cliente.getEdad());
        clienteToUpdate.setIdentificacion(cliente.getIdentificacion());
        clienteToUpdate.setDireccion(cliente.getDireccion());
        clienteToUpdate.setTelefono(cliente.getTelefono());
        clienteToUpdate.setClienteId(cliente.getClienteId());
        clienteToUpdate.setContrasena(cliente.getContrasena());
        clienteToUpdate.setEstado(cliente.getEstado());

        Cliente updatedCliente = clienteRepository.save(clienteToUpdate);
        eventPublisher.publishClienteUpdated(updatedCliente);
        return updatedCliente;
    }

    public void deleteById(Long id) {
        Optional<Cliente> clienteOpt = clienteRepository.findById(id);
        if (clienteOpt.isEmpty()) {
            throw new RuntimeException("Cliente no encontrado con ID: " + id);
        }
        Cliente cliente = clienteOpt.get();
        clienteRepository.deleteById(id);
        eventPublisher.publishClienteDeleted(cliente);
    }

    public List<Cliente> findByEstado(Boolean estado) {
        return clienteRepository.findByEstado(estado);
    }
}