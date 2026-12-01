package cl.duoc.bistro.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "0. Estado del Servicio", description = "Verificación de disponibilidad para Render y monitoreo")
public class HealthController {

    @GetMapping
    @Operation(summary = "Healthcheck del servidor", description = "Retorna estado UP y timestamp UTC del servidor Spring Boot.")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "bistro-backend",
                "version", "1.0.0",
                "timestamp", Instant.now().toString()
        ));
    }
}
