package com.global66.cuenta.controller;

import com.global66.cuenta.dto.MovimientoCreateDTO;
import com.global66.cuenta.entity.Cuenta;
import com.global66.cuenta.entity.Movimiento;
import com.global66.cuenta.service.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/movimientos")
public class MovimientoController {

    @Autowired
    private MovimientoService movimientoService;

    @GetMapping
    public ResponseEntity<List<Movimiento>> getAllMovimientos() {
        try {
            List<Movimiento> movimientos = movimientoService.findAll();
            return ResponseEntity.ok(movimientos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getMovimientoById(@PathVariable Long id) {
        try {
            Optional<Movimiento> movimiento = movimientoService.findById(id);
            if (movimiento.isPresent()) {
                return ResponseEntity.ok(movimiento.get());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Movimiento con ID " + id + " no encontrado"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Error interno del servidor"));
        }
    }

    @GetMapping("/cuenta/{cuentaId}")
    public ResponseEntity<List<Movimiento>> getMovimientosByCuentaId(@PathVariable Long cuentaId) {
        try {
            List<Movimiento> movimientos = movimientoService.findByCuentaId(cuentaId);
            return ResponseEntity.ok(movimientos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<Movimiento>> getMovimientosByClienteAndFecha(
            @PathVariable String clienteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        try {
            List<Movimiento> movimientos = movimientoService.findByClienteIdAndFechaBetween(clienteId, fechaInicio, fechaFin);
            return ResponseEntity.ok(movimientos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<Object> createMovimiento(@Valid @RequestBody MovimientoCreateDTO movimientoDTO) {
        try {
            // Convert DTO to entity
            Movimiento movimiento = new Movimiento();
            movimiento.setFecha(movimientoDTO.getFecha());
            movimiento.setTipoMovimiento(movimientoDTO.getTipoMovimiento());
            movimiento.setValor(movimientoDTO.getValor());
            
            Cuenta cuenta = new Cuenta();
            cuenta.setId(movimientoDTO.getCuenta().getId());
            movimiento.setCuenta(cuenta);
            
            Movimiento savedMovimiento = movimientoService.save(movimiento);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMovimiento);
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Saldo no disponible")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                    .body(new ErrorResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Error interno del servidor"));
        }
    }

    @PostMapping("/cuenta/{cuentaId}")
    public ResponseEntity<Object> createMovimientoSimple(
            @PathVariable Long cuentaId,
            @RequestParam String tipoMovimiento,
            @RequestParam BigDecimal valor) {
        try {
            Movimiento movimiento = movimientoService.createMovimiento(cuentaId, tipoMovimiento, valor);
            return ResponseEntity.status(HttpStatus.CREATED).body(movimiento);
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Saldo no disponible")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                    .body(new ErrorResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Error interno del servidor"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> updateMovimiento(@PathVariable Long id, @Valid @RequestBody Movimiento movimiento) {
        try {
            Movimiento updatedMovimiento = movimientoService.update(id, movimiento);
            return ResponseEntity.ok(updatedMovimiento);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("no encontrado")) {
                return ResponseEntity.notFound().build();
            }
            if (e.getMessage().equals("Saldo no disponible")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                    .body(new ErrorResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Error interno del servidor"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteMovimiento(@PathVariable Long id) {
        try {
            movimientoService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Error interno del servidor"));
        }
    }

    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}