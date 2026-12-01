package cl.duoc.bistro.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

public class ReservaDTOs {

    public record ReservaRequest(
            @NotBlank(message = "El nombre del titular es obligatorio") String nombre,
            @NotBlank(message = "El correo es obligatorio") @Email String correo,
            String telefono,
            @Min(1) @Max(20) Integer personas,
            @NotBlank(message = "La fecha de reserva es obligatoria") String fecha,
            @NotBlank(message = "El horario es obligatorio") String hora,
            List<Map<String, Object>> preorden,
            Integer totalPreorden
    ) {}

    public record ReservaResponse(
            Long id,
            String codigo,
            String nombre,
            String correo,
            String telefono,
            Integer personas,
            String fecha,
            String hora,
            List<Map<String, Object>> preorden,
            Integer totalPreorden
    ) {}
}
