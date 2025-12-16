package com.global66.cliente.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ReporteEstadoCuentaDTO {
    private String cliente;
    private String identificacion;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private List<CuentaReporte> cuentas;

    public ReporteEstadoCuentaDTO() {}

    public ReporteEstadoCuentaDTO(String cliente, String identificacion, LocalDateTime fechaInicio, 
                                 LocalDateTime fechaFin, List<CuentaReporte> cuentas) {
        this.cliente = cliente;
        this.identificacion = identificacion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.cuentas = cuentas;
    }

    public static class CuentaReporte {
        private String numeroCuenta;
        private String tipoCuenta;
        private BigDecimal saldoInicial;
        private BigDecimal saldoActual;
        private Boolean estado;
        private List<MovimientoReporte> movimientos;

        public CuentaReporte() {}

        public CuentaReporte(String numeroCuenta, String tipoCuenta, BigDecimal saldoInicial, 
                           BigDecimal saldoActual, Boolean estado, List<MovimientoReporte> movimientos) {
            this.numeroCuenta = numeroCuenta;
            this.tipoCuenta = tipoCuenta;
            this.saldoInicial = saldoInicial;
            this.saldoActual = saldoActual;
            this.estado = estado;
            this.movimientos = movimientos;
        }

        public String getNumeroCuenta() { return numeroCuenta; }
        public void setNumeroCuenta(String numeroCuenta) { this.numeroCuenta = numeroCuenta; }
        public String getTipoCuenta() { return tipoCuenta; }
        public void setTipoCuenta(String tipoCuenta) { this.tipoCuenta = tipoCuenta; }
        public BigDecimal getSaldoInicial() { return saldoInicial; }
        public void setSaldoInicial(BigDecimal saldoInicial) { this.saldoInicial = saldoInicial; }
        public BigDecimal getSaldoActual() { return saldoActual; }
        public void setSaldoActual(BigDecimal saldoActual) { this.saldoActual = saldoActual; }
        public Boolean getEstado() { return estado; }
        public void setEstado(Boolean estado) { this.estado = estado; }
        public List<MovimientoReporte> getMovimientos() { return movimientos; }
        public void setMovimientos(List<MovimientoReporte> movimientos) { this.movimientos = movimientos; }
    }

    public static class MovimientoReporte {
        private LocalDateTime fecha;
        private String tipoMovimiento;
        private BigDecimal valor;
        private BigDecimal saldo;

        public MovimientoReporte() {}

        public MovimientoReporte(LocalDateTime fecha, String tipoMovimiento, BigDecimal valor, BigDecimal saldo) {
            this.fecha = fecha;
            this.tipoMovimiento = tipoMovimiento;
            this.valor = valor;
            this.saldo = saldo;
        }

        public LocalDateTime getFecha() { return fecha; }
        public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
        public String getTipoMovimiento() { return tipoMovimiento; }
        public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
        public BigDecimal getValor() { return valor; }
        public void setValor(BigDecimal valor) { this.valor = valor; }
        public BigDecimal getSaldo() { return saldo; }
        public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public String getIdentificacion() { return identificacion; }
    public void setIdentificacion(String identificacion) { this.identificacion = identificacion; }
    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDateTime getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDateTime fechaFin) { this.fechaFin = fechaFin; }
    public List<CuentaReporte> getCuentas() { return cuentas; }
    public void setCuentas(List<CuentaReporte> cuentas) { this.cuentas = cuentas; }
}