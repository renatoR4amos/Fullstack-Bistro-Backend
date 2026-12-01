package cl.duoc.bistro.service;

import cl.duoc.bistro.dto.AuthDTOs.*;
import cl.duoc.bistro.model.Rol;
import cl.duoc.bistro.model.Usuario;
import cl.duoc.bistro.repository.BoletaRepository;
import cl.duoc.bistro.repository.UsuarioRepository;
import cl.duoc.bistro.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            BoletaRepository boletaRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.boletaRepository = boletaRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        String id = request.identificador().trim();
        Usuario usuario = usuarioRepository.findByRut(id)
                .or(() -> usuarioRepository.findByCorreoIgnoreCase(id))
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.clave(), usuario.getPasswordHash())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }

        return buildAuthResponse(usuario);
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String rut = req.rut().trim();
        String correo = req.correo().trim().toLowerCase();

        if (usuarioRepository.existsByRut(rut)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El RUT ingresado ya se encuentra registrado.");
        }
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo electrónico ya se encuentra registrado.");
        }

        Usuario nuevo = new Usuario();
        nuevo.setRut(rut);
        nuevo.setNombre(req.nombre().trim());
        nuevo.setCorreo(correo);
        nuevo.setPasswordHash(passwordEncoder.encode(req.clave()));
        nuevo.setRol(Rol.CLIENTE);
        nuevo.setTelefono(req.telefono());
        nuevo.setDireccion(req.direccion());
        nuevo.setDepartamento(req.departamento());
        nuevo.setRegion(req.region() != null ? req.region() : "Región Metropolitana de Santiago");
        nuevo.setComuna(req.comuna() != null ? req.comuna() : "Cerrillos");
        nuevo.setIndicaciones(req.indicaciones());

        Usuario guardado = usuarioRepository.save(nuevo);
        return buildAuthResponse(guardado);
    }

    public AuthResponse refresh(RefreshRequest req) {
        String token = req.refreshToken().trim();
        if (!jwtService.isTokenValid(token, "REFRESH")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token inválido o expirado.");
        }
        String rut = jwtService.extractSubject(token);
        Usuario usuario = usuarioRepository.findByRut(rut)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado."));
        return buildAuthResponse(usuario);
    }

    public UsuarioDTO getPerfilActual(String rut) {
        Usuario usuario = usuarioRepository.findByRut(rut)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
        long compras = boletaRepository.countByUsuarioId(usuario.getId());
        return UsuarioDTO.fromEntity(usuario, compras);
    }

    private AuthResponse buildAuthResponse(Usuario usuario) {
        String access = jwtService.generateAccessToken(usuario);
        String refresh = jwtService.generateRefreshToken(usuario);
        long compras = boletaRepository.countByUsuarioId(usuario.getId());
        return new AuthResponse(
                access,
                refresh,
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                UsuarioDTO.fromEntity(usuario, compras)
        );
    }
}
