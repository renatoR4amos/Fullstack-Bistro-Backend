package cl.duoc.bistro.dto;

import cl.duoc.bistro.model.Boleta;
import cl.duoc.bistro.model.DetalleBoleta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BoletaDTOs {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public record ClienteBoletaDTO(
            @NotBlank(message = "El nombre del cliente es obligatorio") String nombre,
            String apellidos,
            @NotBlank(message = "El correo del cliente es obligatorio") @Email String correo
    ) {}

    public record DireccionBoletaDTO(
            @NotBlank(message = "La calle de entrega es obligatoria") String calle,
            String departamento,
            String region,
            @NotBlank(message = "La comuna es obligatoria") String comuna,
            String indicaciones
    ) {}

    public record BoletaItemRequest(
            @NotNull(message = "El ID de producto es obligatorio") Long id,
            @NotNull @Min(value = 1, message = "La cantidad debe ser mayor a 0") Integer cantidad
    ) {}

    public record BoletaRequest(
            String codigo,
            @Valid @NotNull ClienteBoletaDTO cliente,
            @Valid @NotNull DireccionBoletaDTO direccion,
            @Valid @NotEmpty(message = "La boleta debe contener al menos un producto") List<BoletaItemRequest> items,
            String estado
    ) {}

    public record EstadoBoletaRequest(
            @NotBlank(message = "El estado es obligatorio") String estado
    ) {}

    public record BoletaItemResponse(
            Long id,
            Long productoId,
            String nombre,
            String imagen,
            Integer precio,
            Integer cantidad,
            Integer subtotal
    ) {
        public static BoletaItemResponse fromEntity(DetalleBoleta d) {
            return new BoletaItemResponse(
                    d.getId(),
                    d.getProducto() != null ? d.getProducto().getId() : null,
                    d.getProductoNombre(),
                    d.getProductoImagen(),
                    d.getPrecioUnitario(),
                    d.getCantidad(),
                    d.getSubtotal()
            );
        }
    }

    public record BoletaResponse(
            Long id,
            String codigo,
            String fecha,
            ClienteBoletaDTO cliente,
            DireccionBoletaDTO direccion,
            List<BoletaItemResponse> items,
            Integer total,
            String estado
    ) {
        public static BoletaResponse fromEntity(Boleta b) {
            return new BoletaResponse(
                    b.getId(),
                    b.getCodigo(),
                    b.getFecha() != null ? b.getFecha().format(FMT) : "",
                    new ClienteBoletaDTO(b.getClienteNombre(), b.getClienteApellidos(), b.getClienteCorreo()),
                    new DireccionBoletaDTO(
                            b.getDireccionCalle(),
                            b.getDireccionDepto(),
                            b.getDireccionRegion(),
                            b.getDireccionComuna(),
                            b.getDireccionIndicaciones()
                    ),
                    b.getDetalles().stream().map(BoletaItemResponse::fromEntity).toList(),
                    b.getTotal(),
                    b.getEstado()
            );
        }
    }
}
