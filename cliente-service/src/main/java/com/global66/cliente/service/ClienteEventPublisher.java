package com.global66.cliente.service;

import com.global66.cliente.config.RabbitConfig;
import com.global66.cliente.dto.ClienteEventDTO;
import com.global66.cliente.entity.Cliente;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClienteEventPublisher {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void publishClienteCreated(Cliente cliente) {
        ClienteEventDTO event = new ClienteEventDTO(
            "CLIENTE_CREATED",
            cliente.getClienteId(),
            cliente.getNombre(),
            cliente.getIdentificacion(),
            cliente.getEstado()
        );
        
        rabbitTemplate.convertAndSend(
            RabbitConfig.CLIENT_EVENTS_EXCHANGE,
            RabbitConfig.CLIENT_CREATED_ROUTING_KEY,
            event
        );
    }

    public void publishClienteUpdated(Cliente cliente) {
        ClienteEventDTO event = new ClienteEventDTO(
            "CLIENTE_UPDATED",
            cliente.getClienteId(),
            cliente.getNombre(),
            cliente.getIdentificacion(),
            cliente.getEstado()
        );
        
        rabbitTemplate.convertAndSend(
            RabbitConfig.CLIENT_EVENTS_EXCHANGE,
            RabbitConfig.CLIENT_UPDATED_ROUTING_KEY,
            event
        );
    }

    public void publishClienteDeleted(Cliente cliente) {
        ClienteEventDTO event = new ClienteEventDTO(
            "CLIENTE_DELETED",
            cliente.getClienteId(),
            cliente.getNombre(),
            cliente.getIdentificacion(),
            cliente.getEstado()
        );
        
        rabbitTemplate.convertAndSend(
            RabbitConfig.CLIENT_EVENTS_EXCHANGE,
            RabbitConfig.CLIENT_DELETED_ROUTING_KEY,
            event
        );
    }
}