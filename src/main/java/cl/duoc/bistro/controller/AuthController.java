package cl.duoc.bistro.controller;

import cl.duoc.bistro.dto.AuthDTOs.*;
import cl.duoc.bistro.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "1. Autenticación Dashboard (JWT)", description = "Acceso administrativo simple por contraseña con emisión, validación y renovación de tokens JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Ingresar al Dashboard Administrador", description = "Valida la contraseña administrativa con BCrypt y retorna accessToken + refreshToken JWT.")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar Access Token JWT", description = "Recibe un refreshToken válido y emite un nuevo par de tokens JWT sin volver a pedir contraseña.")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Validar sesión JWT activa", description = "Verifica el token JWT actual contra el servidor para mantener la sesión del administrador tras recargas (F5).")
    public ResponseEntity<UsuarioDTO> me(Authentication authentication) {
        return ResponseEntity.ok(authService.getPerfilActual(authentication.getName()));
    }
}
