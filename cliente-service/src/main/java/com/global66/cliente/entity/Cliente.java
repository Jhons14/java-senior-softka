package com.global66.cliente.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "persona_id")
public class Cliente extends Persona {

    @NotBlank(message = "ClienteId es requerido")
    @Column(nullable = false, unique = true, length = 20)
    private String clienteId;

    @NotBlank(message = "Contraseña es requerida")
    @Column(nullable = false, length = 255)
    private String contrasena;

    @NotNull(message = "Estado es requerido")
    @Column(nullable = false)
    private Boolean estado;

    public Cliente() {
        super();
    }

    public Cliente(String nombre, String genero, Integer edad, String identificacion, String direccion, 
                   String telefono, String clienteId, String contrasena, Boolean estado) {
        super(nombre, genero, edad, identificacion, direccion, telefono);
        this.clienteId = clienteId;
        this.contrasena = contrasena;
        this.estado = estado;
    }

    public String getClienteId() {
        return clienteId;
    }

    public void setClienteId(String clienteId) {
        this.clienteId = clienteId;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
}