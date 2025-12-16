package com.global66.cliente.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/reportes")
public class ReporteController {

    @Autowired
    private RestTemplate restTemplate;

    @GetMapping
    public ResponseEntity<Object> generarEstadoCuenta(
            @RequestParam(name = "cliente", required = false) String cliente,
            @RequestParam(name = "clienteId", required = false) String clienteId,
            @RequestParam(name = "fechaInicio", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(name = "fechaFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(name = "fecha", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        
        try {
            // Determine which client parameter was used
            String clienteParam = cliente != null ? cliente : clienteId;
            if (clienteParam == null) {
                return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Parameter 'cliente' or 'clienteId' is required"));
            }
            
            // Determine date range
            LocalDate startDate, endDate;
            if (fecha != null) {
                // Single date - use as both start and end
                startDate = fecha;
                endDate = fecha;
            } else if (fechaInicio != null && fechaFin != null) {
                // Date range
                startDate = fechaInicio;
                endDate = fechaFin;
            } else {
                return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Either 'fecha' or both 'fechaInicio' and 'fechaFin' are required"));
            }

            // Get client accounts from cuenta-service
            String cuentasUrl = "http://cuenta-service:8082/cuentas";
            
            try {
                // Get all accounts and filter by clienteId
                Object[] allAccounts = restTemplate.getForObject(cuentasUrl, Object[].class);
                List<Map<String, Object>> clientAccounts = new ArrayList<>();
                BigDecimal totalBalance = BigDecimal.ZERO;
                
                if (allAccounts != null) {
                    for (Object accountObj : allAccounts) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> account = (Map<String, Object>) accountObj;
                        
                        if (clienteParam.equals(account.get("clienteId"))) {
                            // Filter and format transactions within date range
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> allMovimientos = (List<Map<String, Object>>) account.get("movimientos");
                            List<Map<String, Object>> filteredMovimientos = new ArrayList<>();
                            
                            if (allMovimientos != null) {
                                for (Map<String, Object> mov : allMovimientos) {
                                    String fechaStr = (String) mov.get("fecha");
                                    LocalDateTime movFecha = LocalDateTime.parse(fechaStr);
                                    LocalDate movDate = movFecha.toLocalDate();
                                    
                                    if (!movDate.isBefore(startDate) && !movDate.isAfter(endDate)) {
                                        Map<String, Object> transaction = new HashMap<>();
                                        transaction.put("fecha", fechaStr);
                                        transaction.put("tipo", mov.get("tipoMovimiento"));
                                        transaction.put("valor", mov.get("valor"));
                                        transaction.put("saldo", mov.get("saldo"));
                                        filteredMovimientos.add(transaction);
                                    }
                                }
                            }
                            
                            Map<String, Object> accountSummary = new HashMap<>();
                            accountSummary.put("numeroCuenta", account.get("numeroCuenta"));
                            accountSummary.put("tipoCuenta", account.get("tipoCuenta"));
                            accountSummary.put("estado", account.get("estado"));
                            accountSummary.put("saldoInicial", account.get("saldoInicial"));
                            accountSummary.put("saldoDisponible", account.get("saldoDisponible"));
                            accountSummary.put("transacciones", filteredMovimientos);
                            
                            clientAccounts.add(accountSummary);
                            
                            Object saldoDisponible = account.get("saldoDisponible");
                            if (saldoDisponible instanceof Number) {
                                totalBalance = totalBalance.add(BigDecimal.valueOf(((Number) saldoDisponible).doubleValue()));
                            }
                        }
                    }
                }
                
                // Build comprehensive account statement
                Map<String, Object> estadoCuenta = new HashMap<>();
                estadoCuenta.put("cliente", clienteParam);
                estadoCuenta.put("periodo", Map.of(
                    "fechaInicio", startDate,
                    "fechaFin", endDate
                ));
                estadoCuenta.put("fechaGeneracion", LocalDateTime.now());
                estadoCuenta.put("resumen", Map.of(
                    "totalCuentas", clientAccounts.size(),
                    "saldoTotalDisponible", totalBalance
                ));
                estadoCuenta.put("cuentas", clientAccounts);
                
                return ResponseEntity.ok(estadoCuenta);
                
            } catch (Exception e) {
                // If cuenta-service is not available, return a simplified response
                Map<String, Object> errorReport = new HashMap<>();
                errorReport.put("cliente", clienteParam);
                errorReport.put("periodo", Map.of("fechaInicio", startDate, "fechaFin", endDate));
                errorReport.put("error", "No se pudo conectar con el servicio de cuentas");
                errorReport.put("mensaje", "Reporte simplificado - servicio de cuentas no disponible");
                return ResponseEntity.ok(errorReport);
            }
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                               .body(new ErrorResponse("Error interno del servidor: " + e.getMessage()));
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