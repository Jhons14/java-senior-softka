package com.global66.cuenta.service;

import com.global66.cuenta.entity.Cuenta;
import com.global66.cuenta.entity.Movimiento;
import com.global66.cuenta.repository.CuentaRepository;
import com.global66.cuenta.repository.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MovimientoService {

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    public List<Movimiento> findAll() {
        return movimientoRepository.findAll();
    }

    public Optional<Movimiento> findById(Long id) {
        return movimientoRepository.findById(id);
    }

    public List<Movimiento> findByCuentaId(Long cuentaId) {
        return movimientoRepository.findByCuentaIdOrderByFechaDesc(cuentaId);
    }

    public List<Movimiento> findByClienteIdAndFechaBetween(String clienteId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return movimientoRepository.findByClienteIdAndFechaBetween(clienteId, fechaInicio, fechaFin);
    }

    public Movimiento createMovimiento(Long cuentaId, String tipoMovimiento, BigDecimal valor) {
        Optional<Cuenta> cuentaOpt = cuentaRepository.findById(cuentaId);
        if (cuentaOpt.isEmpty()) {
            throw new RuntimeException("Cuenta no encontrada con ID: " + cuentaId);
        }

        Cuenta cuenta = cuentaOpt.get();
        if (!cuenta.getEstado()) {
            throw new RuntimeException("La cuenta está inactiva");
        }

        BigDecimal saldoActual = cuenta.getSaldoDisponible();
        BigDecimal nuevoSaldo = saldoActual.add(valor);

        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Saldo no disponible");
        }

        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setTipoMovimiento(tipoMovimiento);
        movimiento.setValor(valor);
        movimiento.setSaldo(nuevoSaldo);
        movimiento.setCuenta(cuenta);

        return movimientoRepository.save(movimiento);
    }

    public Movimiento save(Movimiento movimiento) {
        if (movimiento.getFecha() == null) {
            movimiento.setFecha(LocalDateTime.now());
        }

        if (movimiento.getCuenta() == null || movimiento.getCuenta().getId() == null) {
            throw new RuntimeException("Cuenta es requerida para el movimiento");
        }

        // Fetch the complete account from database
        Optional<Cuenta> cuentaOpt = cuentaRepository.findById(movimiento.getCuenta().getId());
        if (cuentaOpt.isEmpty()) {
            throw new RuntimeException("Cuenta no encontrada con ID: " + movimiento.getCuenta().getId());
        }

        Cuenta cuenta = cuentaOpt.get();
        if (!cuenta.getEstado()) {
            throw new RuntimeException("La cuenta está inactiva");
        }

        BigDecimal saldoActual = cuenta.getSaldoDisponible();
        BigDecimal nuevoSaldo = saldoActual.add(movimiento.getValor());

        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Saldo no disponible");
        }

        movimiento.setSaldo(nuevoSaldo);
        movimiento.setCuenta(cuenta); // Use the complete fetched account
        return movimientoRepository.save(movimiento);
    }

    public Movimiento update(Long id, Movimiento movimiento) {
        Optional<Movimiento> existingMovimiento = movimientoRepository.findById(id);
        if (existingMovimiento.isEmpty()) {
            throw new RuntimeException("Movimiento no encontrado con ID: " + id);
        }

        Movimiento movimientoToUpdate = existingMovimiento.get();
        
        movimientoToUpdate.setFecha(movimiento.getFecha());
        movimientoToUpdate.setTipoMovimiento(movimiento.getTipoMovimiento());
        
        BigDecimal saldoActual = movimientoToUpdate.getCuenta().getSaldoDisponible();
        BigDecimal diferencia = movimiento.getValor().subtract(movimientoToUpdate.getValor());
        BigDecimal nuevoSaldo = saldoActual.add(diferencia);

        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Saldo no disponible");
        }

        movimientoToUpdate.setValor(movimiento.getValor());
        movimientoToUpdate.setSaldo(nuevoSaldo);

        return movimientoRepository.save(movimientoToUpdate);
    }

    public void deleteById(Long id) {
        if (!movimientoRepository.existsById(id)) {
            throw new RuntimeException("Movimiento no encontrado con ID: " + id);
        }
        movimientoRepository.deleteById(id);
    }
}