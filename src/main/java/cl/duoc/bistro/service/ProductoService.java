package cl.duoc.bistro.service;

import cl.duoc.bistro.dto.ProductoDTOs.*;
import cl.duoc.bistro.model.Categoria;
import cl.duoc.bistro.model.Producto;
import cl.duoc.bistro.repository.CategoriaRepository;
import cl.duoc.bistro.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<ProductoResponse> listarTodos(String categoria) {
        List<Producto> lista = (categoria != null && !categoria.isBlank())
                ? productoRepository.findByCategoriaNombreIgnoreCase(categoria.trim())
                : productoRepository.findAll();
        return lista.stream().map(ProductoResponse::fromEntity).toList();
    }

    public List<ProductoResponse> listarOfertas() {
        return productoRepository.findByEnOfertaTrue().stream()
                .map(ProductoResponse::fromEntity)
                .toList();
    }

    public List<ProductoResponse> listarStockCritico() {
        return productoRepository.findProductosStockCritico().stream()
                .map(ProductoResponse::fromEntity)
                .toList();
    }

    public ProductoResponse obtenerPorId(Long id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado con ID: " + id));
        return ProductoResponse.fromEntity(p);
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        Categoria cat = categoriaRepository.findByNombreIgnoreCase(req.categoria().trim())
                .orElseGet(() -> categoriaRepository.save(new Categoria(req.categoria().trim(), "Categoría creada automáticamente")));

        Producto p = new Producto();
        aplicarCampos(p, req, cat);
        return ProductoResponse.fromEntity(productoRepository.save(p));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado con ID: " + id));
        Categoria cat = categoriaRepository.findByNombreIgnoreCase(req.categoria().trim())
                .orElseGet(() -> categoriaRepository.save(new Categoria(req.categoria().trim(), "Categoría creada automáticamente")));

        aplicarCampos(p, req, cat);
        return ProductoResponse.fromEntity(productoRepository.save(p));
    }

    @Transactional
    public ProductoResponse reponerStock(Long id, int cantidad) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado con ID: " + id));
        p.setStock(p.getStock() + cantidad);
        return ProductoResponse.fromEntity(productoRepository.save(p));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado con ID: " + id);
        }
        productoRepository.deleteById(id);
    }

    private void aplicarCampos(Producto p, ProductoRequest req, Categoria cat) {
        p.setNombre(req.nombre().trim());
        p.setPrecio(req.precio());
        boolean oferta = Boolean.TRUE.equals(req.enOferta());
        p.setEnOferta(oferta);
        p.setPrecioOferta(oferta && req.precioOferta() != null && req.precioOferta() > 0 ? req.precioOferta() : null);
        p.setCategoria(cat);
        p.setImagen(req.imagen() != null && !req.imagen().isBlank() ? req.imagen().trim() : "/img/hero-ceviche.jpg");
        p.setDescripcion(req.desc() != null ? req.desc().trim() : "");
        p.setStock(req.stock() != null ? req.stock() : 10);
        p.setStockCritico(req.stockCritico() != null ? req.stockCritico() : 5);
    }
}
