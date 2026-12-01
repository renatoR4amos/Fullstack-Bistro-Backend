package cl.duoc.bistro.dto;

import cl.duoc.bistro.model.Producto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProductoDTOs {

    public record ProductoRequest(
            @NotBlank(message = "El nombre del producto es obligatorio") String nombre,
            @NotNull(message = "El precio es obligatorio") @Min(value = 1, message = "Precio debe ser mayor a 0") Integer precio,
            Integer precioOferta,
            Boolean enOferta,
            @NotBlank(message = "La categoría es obligatoria") String categoria,
            String imagen,
            String desc,
            @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,
            @Min(value = 0, message = "El stock crítico no puede ser negativo") Integer stockCritico
    ) {}

    public record ReponerStockRequest(
            @NotNull @Min(value = 1, message = "La cantidad a reponer debe ser al menos 1") Integer cantidad
    ) {}

    public record ProductoResponse(
            Long id,
            String nombre,
            Integer precio,
            Integer precioOferta,
            Boolean enOferta,
            String categoria,
            Long categoriaId,
            String imagen,
            String desc,
            Integer stock,
            Integer stockCritico,
            boolean stockEnAlerta
    ) {
        public static ProductoResponse fromEntity(Producto p) {
            return new ProductoResponse(
                    p.getId(),
                    p.getNombre(),
                    p.getPrecio(),
                    p.getPrecioOferta(),
                    p.getEnOferta(),
                    p.getCategoria() != null ? p.getCategoria().getNombre() : "",
                    p.getCategoria() != null ? p.getCategoria().getId() : null,
                    p.getImagen(),
                    p.getDescripcion(),
                    p.getStock(),
                    p.getStockCritico(),
                    p.getStock() <= p.getStockCritico()
            );
        }
    }
}
