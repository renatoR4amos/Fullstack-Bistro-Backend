package cl.duoc.bistro.dto;

import cl.duoc.bistro.model.Rol;
import cl.duoc.bistro.model.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDTOs {

    public record LoginRequest(
            @NotBlank(message = "El RUT o correo es obligatorio") String identificador,
            @NotBlank(message = "La contraseña es obligatoria") String clave
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "El RUT es obligatorio") String rut,
            @NotBlank(message = "El nombre completo es obligatorio") String nombre,
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo inválido") String correo,
            @NotBlank(message = "La contraseña es obligatoria") @Size(min = 6, message = "Mínimo 6 caracteres") String clave,
            String telefono,
            String direccion,
            String departamento,
            String region,
            String comuna,
            String indicaciones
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
            String telefono,
            String direccion,
            String departamento,
            String region,
            String comuna,
            String indicaciones,
            long comprasRealizadas
    ) {
        public static UsuarioDTO fromEntity(Usuario u, long compras) {
            return new UsuarioDTO(
                    u.getId(),
                    u.getRut(),
                    u.getNombre(),
                    u.getCorreo(),
                    u.getRol().name(),
                    u.getTelefono(),
                    u.getDireccion(),
                    u.getDepartamento(),
                    u.getRegion(),
                    u.getComuna(),
                    u.getIndicaciones(),
                    compras
            );
        }
    }

    public record UpdateUsuarioRequest(
            String nombre,
            String correo,
            Rol rol,
            String telefono,
            String direccion,
            String departamento,
            String region,
            String comuna,
            String indicaciones
    ) {}

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresInSeconds,
            UsuarioDTO usuario
    ) {}
}
