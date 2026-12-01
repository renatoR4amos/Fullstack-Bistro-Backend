package cl.duoc.bistro.controller;

import cl.duoc.bistro.dto.BoletaDTOs.*;
import cl.duoc.bistro.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "4. Boletas & Órdenes", description = "Checkout público sin cuenta con descuento de stock y gestión administrativa de boletas")
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService) {
        this.boletaService = boletaService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las boletas/órdenes", description = "Retorna historial completo de pedidos (Requiere JWT Administrador).")
    public ResponseEntity<List<BoletaResponse>> listarTodas() {
        return ResponseEntity.ok(boletaService.listarTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener boleta por ID", description = "Retorna detalle completo de una boleta (Requiere JWT Administrador).")
    public ResponseEntity<BoletaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(boletaService.obtenerPorId(id));
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Consultar boleta por código correlativo", description = "Permite al comensal visualizar su boleta tras comprar sin requerir cuenta (Público).")
    public ResponseEntity<BoletaResponse> obtenerPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(boletaService.obtenerPorCodigo(codigo));
    }

    @PostMapping
    @Operation(summary = "Crear nueva boleta (Checkout público)", description = "Recalcula totales desde BD, valida y descuenta stock si es aprobada, sin exigir registro al comensal.")
    public ResponseEntity<BoletaResponse> crear(@Valid @RequestBody BoletaRequest request, Authentication auth) {
        String rut = auth != null ? auth.getName() : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(boletaService.crear(request, rut));
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de boleta", description = "Modifica el estado del pedido (Requiere JWT Administrador).")
    public ResponseEntity<BoletaResponse> actualizarEstado(@PathVariable Long id, @Valid @RequestBody EstadoBoletaRequest request) {
        return ResponseEntity.ok(boletaService.actualizarEstado(id, request.estado()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar boleta", description = "Elimina una orden del registro (Requiere JWT Administrador).")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        boletaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
