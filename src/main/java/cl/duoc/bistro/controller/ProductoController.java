package cl.duoc.bistro.controller;

import cl.duoc.bistro.dto.ProductoDTOs.*;
import cl.duoc.bistro.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "2. Productos (Carta Digital)", description = "CRUD completo de platos, ofertas y control de stock crítico")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos de la carta", description = "Retorna todos los productos o filtrados opcionalmente por categoría (Público).")
    public ResponseEntity<List<ProductoResponse>> listar(@RequestParam(required = false) String categoria) {
        return ResponseEntity.ok(productoService.listarTodos(categoria));
    }

    @GetMapping("/ofertas")
    @Operation(summary = "Listar productos en oferta", description = "Retorna productos con bandera enOferta = true (Público).")
    public ResponseEntity<List<ProductoResponse>> listarOfertas() {
        return ResponseEntity.ok(productoService.listarOfertas());
    }

    @GetMapping("/stock-critico")
    @Operation(summary = "Listar productos con stock crítico", description = "Retorna productos donde stock <= stockCritico (Solo ADMIN).")
    public ResponseEntity<List<ProductoResponse>> listarCriticos() {
        return ResponseEntity.ok(productoService.listarStockCritico());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de producto por ID", description = "Retorna la ficha completa de un plato (Público / VENDEDOR / ADMIN).")
    public ResponseEntity<ProductoResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear nuevo producto", description = "Agrega un nuevo plato a la carta en la base de datos (Solo ADMIN).")
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto existente", description = "Actualiza precio, oferta, stock, categoría o descripción de un plato (Solo ADMIN).")
    public ResponseEntity<ProductoResponse> actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(productoService.actualizar(id, request));
    }

    @PatchMapping("/{id}/reponer")
    @Operation(summary = "Reponer stock de producto", description = "Incrementa el inventario del producto en la cantidad indicada (Solo ADMIN).")
    public ResponseEntity<ProductoResponse> reponer(@PathVariable Long id, @Valid @RequestBody ReponerStockRequest request) {
        return ResponseEntity.ok(productoService.reponerStock(id, request.cantidad()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Elimina definitivamente un producto de la carta (Solo ADMIN).")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
