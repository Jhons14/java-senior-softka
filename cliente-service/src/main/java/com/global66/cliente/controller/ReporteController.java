package com.global66.cliente.controller;

import com.global66.cliente.dto.ReporteEstadoCuentaDTO;
import com.global66.cliente.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/reportes")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping
    public Mono<ResponseEntity<Object>> generarEstadoCuenta(
            @RequestParam String cliente,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        
        return reporteService.generarEstadoCuenta(cliente, fechaInicio, fechaFin)
            .map(reporte -> ResponseEntity.ok((Object) reporte))
            .onErrorResume(error -> {
                if (error.getMessage().contains("Cliente no encontrado")) {
                    return Mono.just(ResponseEntity.notFound().build());
                }
                return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                   .body(new ErrorResponse("Error interno del servidor")));
            });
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