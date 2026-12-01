package cl.duoc.bistro.service;

import cl.duoc.bistro.dto.CategoriaDTOs.*;
import cl.duoc.bistro.model.Categoria;
import cl.duoc.bistro.repository.CategoriaRepository;
import cl.duoc.bistro.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<CategoriaResponse> listarTodas() {
        return categoriaRepository.findAll().stream()
                .map(c -> CategoriaResponse.fromEntity(c, productoRepository.countByCategoriaId(c.getId())))
                .toList();
    }

    public CategoriaResponse obtenerPorId(Long id) {
        Categoria c = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada."));
        return CategoriaResponse.fromEntity(c, productoRepository.countByCategoriaId(c.getId()));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest req) {
        String nombre = req.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría '" + nombre + "' ya existe.");
        }
        Categoria guardada = categoriaRepository.save(new Categoria(nombre, req.descripcion()));
        return CategoriaResponse.fromEntity(guardada, 0);
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest req) {
        Categoria c = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada."));
        c.setNombre(req.nombre().trim());
        c.setDescripcion(req.descripcion());
        Categoria guardada = categoriaRepository.save(c);
        return CategoriaResponse.fromEntity(guardada, productoRepository.countByCategoriaId(guardada.getId()));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria c = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada."));
        if (productoRepository.countByCategoriaId(id) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar la categoría porque tiene productos asociados.");
        }
        categoriaRepository.delete(c);
    }
}
