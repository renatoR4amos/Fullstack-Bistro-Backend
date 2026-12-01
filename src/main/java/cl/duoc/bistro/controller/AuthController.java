package cl.duoc.bistro.controller;

import cl.duoc.bistro.dto.AuthDTOs.*;
import cl.duoc.bistro.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "1. Autenticación & JWT", description = "Login, registro de clientes, validación de sesión activa y renovación de tokens JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión con RUT o correo", description = "Valida credenciales con BCrypt y retorna accessToken + refreshToken JWT junto al perfil y rol del usuario.")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo cliente", description = "Crea una cuenta con rol CLIENTE, encripta contraseña con BCrypt y emite tokens JWT.")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar Access Token JWT", description = "Recibe un refreshToken válido y emite un nuevo par de tokens JWT sin volver a pedir contraseña.")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener perfil autenticado", description = "Verifica el token JWT actual y retorna el perfil real y rol desde la base de datos (persistencia segura ante F5).")
    public ResponseEntity<UsuarioDTO> me(Authentication authentication) {
        return ResponseEntity.ok(authService.getPerfilActual(authentication.getName()));
    }
}
