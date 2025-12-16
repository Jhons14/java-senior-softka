package com.global66.cliente.service;

import com.global66.cliente.dto.ReporteEstadoCuentaDTO;
import com.global66.cliente.entity.Cliente;
import com.global66.cliente.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ReporteService {

    @Autowired
    private ClienteRepository clienteRepository;

    private final WebClient webClient;

    public ReporteService() {
        this.webClient = WebClient.builder()
            .baseUrl("http://cuenta-service:8082")
            .build();
    }

    public Mono<ReporteEstadoCuentaDTO> generarEstadoCuenta(String clienteId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        Optional<Cliente> clienteOpt = clienteRepository.findByClienteId(clienteId);
        
        if (clienteOpt.isEmpty()) {
            return Mono.error(new RuntimeException("Cliente no encontrado con ID: " + clienteId));
        }

        Cliente cliente = clienteOpt.get();

        return webClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/cuentas/cliente/{clienteId}")
                .build(clienteId))
            .retrieve()
            .bodyToMono(List.class)
            .flatMap(cuentas -> {
                List<ReporteEstadoCuentaDTO.CuentaReporte> cuentasReporte = new ArrayList<>();
                
                List<Mono<ReporteEstadoCuentaDTO.CuentaReporte>> cuentaMonos = new ArrayList<>();
                
                for (Object cuentaObj : cuentas) {
                    java.util.Map<String, Object> cuenta = (java.util.Map<String, Object>) cuentaObj;
                    String numeroCuenta = (String) cuenta.get("numeroCuenta");
                    
                    Mono<ReporteEstadoCuentaDTO.CuentaReporte> cuentaMono = webClient.get()
                        .uri(uriBuilder -> uriBuilder
                            .path("/movimientos/cliente/{clienteId}")
                            .queryParam("fechaInicio", fechaInicio.toString())
                            .queryParam("fechaFin", fechaFin.toString())
                            .build(clienteId))
                        .retrieve()
                        .bodyToMono(List.class)
                        .map(movimientos -> {
                            List<ReporteEstadoCuentaDTO.MovimientoReporte> movimientosReporte = new ArrayList<>();
                            
                            for (Object movObj : movimientos) {
                                java.util.Map<String, Object> mov = (java.util.Map<String, Object>) movObj;
                                if (mov.get("cuenta") != null) {
                                    java.util.Map<String, Object> cuentaMov = (java.util.Map<String, Object>) mov.get("cuenta");
                                    if (numeroCuenta.equals(cuentaMov.get("numeroCuenta"))) {
                                        ReporteEstadoCuentaDTO.MovimientoReporte movReporte = new ReporteEstadoCuentaDTO.MovimientoReporte(
                                            LocalDateTime.parse((String) mov.get("fecha")),
                                            (String) mov.get("tipoMovimiento"),
                                            new java.math.BigDecimal(mov.get("valor").toString()),
                                            new java.math.BigDecimal(mov.get("saldo").toString())
                                        );
                                        movimientosReporte.add(movReporte);
                                    }
                                }
                            }
                            
                            return new ReporteEstadoCuentaDTO.CuentaReporte(
                                (String) cuenta.get("numeroCuenta"),
                                (String) cuenta.get("tipoCuenta"),
                                new java.math.BigDecimal(cuenta.get("saldoInicial").toString()),
                                movimientosReporte.isEmpty() ? 
                                    new java.math.BigDecimal(cuenta.get("saldoInicial").toString()) :
                                    movimientosReporte.get(movimientosReporte.size() - 1).getSaldo(),
                                (Boolean) cuenta.get("estado"),
                                movimientosReporte
                            );
                        });
                    
                    cuentaMonos.add(cuentaMono);
                }
                
                return Mono.zip(cuentaMonos, objects -> {
                    for (Object obj : objects) {
                        cuentasReporte.add((ReporteEstadoCuentaDTO.CuentaReporte) obj);
                    }
                    
                    return new ReporteEstadoCuentaDTO(
                        cliente.getNombre(),
                        cliente.getIdentificacion(),
                        fechaInicio,
                        fechaFin,
                        cuentasReporte
                    );
                });
            });
    }
}