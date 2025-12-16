package com.global66.cuenta.service;

import com.global66.cuenta.config.RabbitConfig;
import com.global66.cuenta.dto.ClienteEventDTO;
import com.global66.cuenta.entity.Cuenta;
import com.global66.cuenta.repository.CuentaRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClienteEventConsumer {

    @Autowired
    private CuentaRepository cuentaRepository;

    @RabbitListener(queues = RabbitConfig.CUENTA_CLIENT_EVENTS_QUEUE)
    public void handleClienteEvent(ClienteEventDTO event) {
        switch (event.getEventType()) {
            case "CLIENTE_CREATED":
                handleClienteCreated(event);
                break;
            case "CLIENTE_UPDATED":
                handleClienteUpdated(event);
                break;
            case "CLIENTE_DELETED":
                handleClienteDeleted(event);
                break;
            default:
                System.out.println("Unknown client event type: " + event.getEventType());
        }
    }

    private void handleClienteCreated(ClienteEventDTO event) {
        System.out.println("Cliente created event received: " + event.getClienteId());
    }

    private void handleClienteUpdated(ClienteEventDTO event) {
        System.out.println("Cliente updated event received: " + event.getClienteId());
        
        List<Cuenta> cuentas = cuentaRepository.findByClienteId(event.getClienteId());
        if (!cuentas.isEmpty()) {
            System.out.println("Found " + cuentas.size() + " accounts for updated client: " + event.getClienteId());
            if (!event.getEstado()) {
                cuentas.forEach(cuenta -> {
                    cuenta.setEstado(false);
                    cuentaRepository.save(cuenta);
                    System.out.println("Deactivated account: " + cuenta.getNumeroCuenta());
                });
            }
        }
    }

    private void handleClienteDeleted(ClienteEventDTO event) {
        System.out.println("Cliente deleted event received: " + event.getClienteId());
        
        List<Cuenta> cuentas = cuentaRepository.findByClienteId(event.getClienteId());
        if (!cuentas.isEmpty()) {
            System.out.println("Found " + cuentas.size() + " accounts for deleted client: " + event.getClienteId());
            cuentas.forEach(cuenta -> {
                cuenta.setEstado(false);
                cuentaRepository.save(cuenta);
                System.out.println("Deactivated account: " + cuenta.getNumeroCuenta() + " due to client deletion");
            });
        }
    }
}