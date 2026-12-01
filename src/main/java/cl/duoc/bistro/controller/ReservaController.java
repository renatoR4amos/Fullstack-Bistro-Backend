package cl.duoc.bistro.controller;

import cl.duoc.bistro.dto.ReservaDTOs.*;
import cl.duoc.bistro.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservas")
@Tag(name = "5. Reservas de Mesas", description = "Agendamiento de mesas con pre-orden, búsqueda por código único y directorio Gmail")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las reservas", description = "Retorna el directorio completo de reservas y contactos Gmail (Solo ADMIN).")
    public ResponseEntity<List<ReservaResponse>> listarTodas() {
        return ResponseEntity.ok(reservaService.listarTodas());
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Consultar reserva por código único", description = "Busca una reserva por su código alfanumérico (ej. RES-DEMO1) (Público).")
    public ResponseEntity<ReservaResponse> obtenerPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(reservaService.obtenerPorCodigo(codigo));
    }

    @PostMapping
    @Operation(summary = "Crear reserva de mesa", description = "Agenda una mesa presencial con pre-orden opcional y genera código único (Público).")
    public ResponseEntity<ReservaResponse> crear(@Valid @RequestBody ReservaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.crear(request));
    }

    @DeleteMapping("/codigo/{codigo}")
    @Operation(summary = "Cancelar reserva por código", description = "Permite al comensal cancelar su reserva mediante el código único (Público).")
    public ResponseEntity<Void> eliminarPorCodigo(@PathVariable String codigo) {
        reservaService.eliminarPorCodigo(codigo);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar reserva por ID", description = "Elimina una reserva desde el panel administrativo (Solo ADMIN).")
    public ResponseEntity<Void> eliminarPorId(@PathVariable Long id) {
        reservaService.eliminarPorId(id);
        return ResponseEntity.noContent().build();
    }
}
