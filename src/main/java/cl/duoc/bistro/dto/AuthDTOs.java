package cl.duoc.bistro.dto;

import cl.duoc.bistro.model.Usuario;
import jakarta.validation.constraints.NotBlank;

public class AuthDTOs {

    public record LoginRequest(
            String identificador,
            @NotBlank(message = "La contraseña de acceso es obligatoria") String clave
    ) {}

    public record RefreshRequest(
            @NotBlank(message = "El refreshToken es obligatorio") String refreshToken
    ) {}

    public record UsuarioDTO(
            Long id,
            String rut,
            String nombre,
            String correo,
            String rol,
            String telefono
    ) {
        public static UsuarioDTO fromEntity(Usuario u) {
            return new UsuarioDTO(
                    u.getId(),
                    u.getRut(),
                    u.getNombre(),
                    u.getCorreo(),
                    u.getRol().name(),
                    u.getTelefono()
            );
        }
    }

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresInSeconds,
            UsuarioDTO usuario
    ) {}
}
