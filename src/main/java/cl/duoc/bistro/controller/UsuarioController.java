package cl.duoc.bistro.controller;

import cl.duoc.bistro.dto.AuthDTOs.UpdateUsuarioRequest;
import cl.duoc.bistro.dto.AuthDTOs.UsuarioDTO;
import cl.duoc.bistro.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "6. Gestión de Usuarios", description = "Administración de cuentas y roles de usuarios (Solo ADMIN)")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios registrados", description = "Retorna todos los usuarios con su rol y conteo de compras (Solo ADMIN).")
    public ResponseEntity<List<UsuarioDTO>> listar() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID", description = "Retorna detalle de un usuario específico (Solo ADMIN).")
    public ResponseEntity<UsuarioDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario o rol", description = "Modifica datos de contacto o asigna rol ADMIN/VENDEDOR/CLIENTE (Solo ADMIN).")
    public ResponseEntity<UsuarioDTO> actualizar(@PathVariable Long id, @RequestBody UpdateUsuarioRequest request) {
        return ResponseEntity.ok(usuarioService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario", description = "Elimina una cuenta de usuario impidiendo auto-eliminación (Solo ADMIN).")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, Authentication auth) {
        usuarioService.eliminar(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
