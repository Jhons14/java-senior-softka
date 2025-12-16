package com.global66.cuenta.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MovimientoCreateDTO {
    
    private LocalDateTime fecha;
    
    @NotBlank(message = "Tipo de movimiento es requerido")
    private String tipoMovimiento;
    
    @NotNull(message = "Valor es requerido")
    private BigDecimal valor;
    
    @NotNull(message = "Cuenta es requerida")
    private CuentaDTO cuenta;
    
    public MovimientoCreateDTO() {}
    
    public LocalDateTime getFecha() {
        return fecha;
    }
    
    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
    
    public String getTipoMovimiento() {
        return tipoMovimiento;
    }
    
    public void setTipoMovimiento(String tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }
    
    public BigDecimal getValor() {
        return valor;
    }
    
    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }
    
    public CuentaDTO getCuenta() {
        return cuenta;
    }
    
    public void setCuenta(CuentaDTO cuenta) {
        this.cuenta = cuenta;
    }
    
    public static class CuentaDTO {
        @NotNull(message = "ID de cuenta es requerido")
        private Long id;
        
        public CuentaDTO() {}
        
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
    }
}