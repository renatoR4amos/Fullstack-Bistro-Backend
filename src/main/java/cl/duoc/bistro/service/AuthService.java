package cl.duoc.bistro.service;

import cl.duoc.bistro.dto.AuthDTOs.*;
import cl.duoc.bistro.model.Rol;
import cl.duoc.bistro.model.Usuario;
import cl.duoc.bistro.repository.UsuarioRepository;
import cl.duoc.bistro.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        Usuario usuario;
        if (request.identificador() != null && !request.identificador().isBlank()) {
            String id = request.identificador().trim();
            usuario = usuarioRepository.findByRut(id)
                    .or(() -> usuarioRepository.findByCorreoIgnoreCase(id))
                    .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
        } else {
            // Acceso simplificado al Dashboard del dueño solo con contraseña
            usuario = usuarioRepository.findAll().stream()
                    .filter(u -> u.getRol() == Rol.ADMIN)
                    .findFirst()
                    .orElseThrow(() -> new BadCredentialsException("Administrador no configurado"));
        }

        if (!passwordEncoder.matches(request.clave(), usuario.getPasswordHash())) {
            throw new BadCredentialsException("Contraseña incorrecta");
        }

        return buildAuthResponse(usuario);
    }

    public AuthResponse refresh(RefreshRequest req) {
        String token = req.refreshToken().trim();
        if (!jwtService.isTokenValid(token, "REFRESH")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token inválido o expirado.");
        }
        String rut = jwtService.extractSubject(token);
        Usuario usuario = usuarioRepository.findByRut(rut)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Administrador no encontrado."));
        return buildAuthResponse(usuario);
    }

    public UsuarioDTO getPerfilActual(String rut) {
        Usuario usuario = usuarioRepository.findByRut(rut)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Administrador no encontrado."));
        return UsuarioDTO.fromEntity(usuario);
    }

    private AuthResponse buildAuthResponse(Usuario usuario) {
        String access = jwtService.generateAccessToken(usuario);
        String refresh = jwtService.generateRefreshToken(usuario);
        return new AuthResponse(
                access,
                refresh,
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                UsuarioDTO.fromEntity(usuario)
        );
    }
}
