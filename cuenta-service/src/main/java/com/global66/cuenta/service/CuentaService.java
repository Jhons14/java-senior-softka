package com.global66.cuenta.service;

import com.global66.cuenta.entity.Cuenta;
import com.global66.cuenta.repository.CuentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CuentaService {

    @Autowired
    private CuentaRepository cuentaRepository;

    public List<Cuenta> findAll() {
        return cuentaRepository.findAll();
    }

    public Optional<Cuenta> findById(Long id) {
        return cuentaRepository.findById(id);
    }

    public Optional<Cuenta> findByNumeroCuenta(String numeroCuenta) {
        return cuentaRepository.findByNumeroCuenta(numeroCuenta);
    }

    public List<Cuenta> findByClienteId(String clienteId) {
        return cuentaRepository.findByClienteId(clienteId);
    }

    public List<Cuenta> findByEstado(Boolean estado) {
        return cuentaRepository.findByEstado(estado);
    }

    public Cuenta save(Cuenta cuenta) {
        if (cuentaRepository.existsByNumeroCuenta(cuenta.getNumeroCuenta())) {
            throw new RuntimeException("Ya existe una cuenta con el número: " + cuenta.getNumeroCuenta());
        }
        return cuentaRepository.save(cuenta);
    }

    public Cuenta update(Long id, Cuenta cuenta) {
        Optional<Cuenta> existingCuenta = cuentaRepository.findById(id);
        if (existingCuenta.isEmpty()) {
            throw new RuntimeException("Cuenta no encontrada con ID: " + id);
        }

        Cuenta cuentaToUpdate = existingCuenta.get();
        
        if (!cuentaToUpdate.getNumeroCuenta().equals(cuenta.getNumeroCuenta()) && 
            cuentaRepository.existsByNumeroCuenta(cuenta.getNumeroCuenta())) {
            throw new RuntimeException("Ya existe una cuenta con el número: " + cuenta.getNumeroCuenta());
        }

        cuentaToUpdate.setNumeroCuenta(cuenta.getNumeroCuenta());
        cuentaToUpdate.setTipoCuenta(cuenta.getTipoCuenta());
        cuentaToUpdate.setSaldoInicial(cuenta.getSaldoInicial());
        cuentaToUpdate.setEstado(cuenta.getEstado());
        cuentaToUpdate.setClienteId(cuenta.getClienteId());

        return cuentaRepository.save(cuentaToUpdate);
    }

    public void deleteById(Long id) {
        if (!cuentaRepository.existsById(id)) {
            throw new RuntimeException("Cuenta no encontrada con ID: " + id);
        }
        cuentaRepository.deleteById(id);
    }
}