package cl.duoc.bistro.repository;

import cl.duoc.bistro.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByEnOfertaTrue();
    List<Producto> findByCategoriaNombreIgnoreCase(String categoriaNombre);
    long countByCategoriaId(Long categoriaId);

    @Query("SELECT p FROM Producto p WHERE p.stock <= p.stockCritico ORDER BY p.stock ASC")
    List<Producto> findProductosStockCritico();
}
