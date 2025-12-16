package com.global66.cliente.dto;

import java.time.LocalDateTime;

public class ClienteEventDTO {
    private String eventType;
    private LocalDateTime timestamp;
    private String clienteId;
    private String nombre;
    private String identificacion;
    private Boolean estado;

    public ClienteEventDTO() {
        this.timestamp = LocalDateTime.now();
    }

    public ClienteEventDTO(String eventType, String clienteId, String nombre, String identificacion, Boolean estado) {
        this();
        this.eventType = eventType;
        this.clienteId = clienteId;
        this.nombre = nombre;
        this.identificacion = identificacion;
        this.estado = estado;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getClienteId() {
        return clienteId;
    }

    public void setClienteId(String clienteId) {
        this.clienteId = clienteId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
}