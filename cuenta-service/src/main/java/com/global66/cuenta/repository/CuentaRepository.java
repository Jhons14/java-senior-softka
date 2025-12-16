package com.global66.cuenta.repository;

import com.global66.cuenta.entity.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {
    
    Optional<Cuenta> findByNumeroCuenta(String numeroCuenta);
    
    List<Cuenta> findByClienteId(String clienteId);
    
    List<Cuenta> findByEstado(Boolean estado);
    
    List<Cuenta> findByClienteIdAndEstado(String clienteId, Boolean estado);
    
    boolean existsByNumeroCuenta(String numeroCuenta);
}