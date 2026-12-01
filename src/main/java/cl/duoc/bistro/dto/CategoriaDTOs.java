package cl.duoc.bistro.dto;

import cl.duoc.bistro.model.Categoria;
import jakarta.validation.constraints.NotBlank;

public class CategoriaDTOs {

    public record CategoriaRequest(
            @NotBlank(message = "El nombre de la categoría es obligatorio") String nombre,
            String descripcion
    ) {}

    public record CategoriaResponse(
            Long id,
            String nombre,
            String descripcion,
            long cantidadProductos
    ) {
        public static CategoriaResponse fromEntity(Categoria c, long cantidadProductos) {
            return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion(), cantidadProductos);
        }
    }
}
