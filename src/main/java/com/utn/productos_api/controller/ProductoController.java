package com.utn.productos_api.controller;

import com.utn.productos_api.dto.ActualizarStockDTO;
import com.utn.productos_api.dto.ProductoDTO;
import com.utn.productos_api.dto.ProductoResponseDTO;
import com.utn.productos_api.exception.ProductoNotFoundException;
import com.utn.productos_api.model.Categoria;
import com.utn.productos_api.model.Producto;
import com.utn.productos_api.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Gestión de Productos", description = "Endpoints para administrar productos del e-commerce")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // 1. Crear producto (POST)
    @PostMapping
    @Operation(summary = "Crear un nuevo producto", description = "Guarda un producto en la base de datos y devuelve el producto creado")
    public ResponseEntity<ProductoResponseDTO> crearProducto(@Valid @RequestBody ProductoDTO productoDTO) {
        Producto producto = mapToEntity(productoDTO);
        Producto nuevoProducto = productoService.crearProducto(producto);
        return new ResponseEntity<>(mapToResponseDTO(nuevoProducto), HttpStatus.CREATED);
    }

    // 2. Obtener todos (GET)
    @GetMapping
    @Operation(summary = "Listar todos los productos", description = "Obtiene una lista completa de los productos disponibles")
    public ResponseEntity<List<ProductoResponseDTO>> listarProductos() {
        List<Producto> productos = productoService.obtenerTodos();
        List<ProductoResponseDTO> response = productos.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // 3. Obtener por ID (GET)
    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID", description = "Busca un producto específico por su identificador único")
    public ResponseEntity<ProductoResponseDTO> obtenerPorId(@PathVariable Long id) {
        Producto producto = productoService.obtenerPorId(id)
                .orElseThrow(() -> new ProductoNotFoundException("Producto no encontrado con ID: " + id));
        return ResponseEntity.ok(mapToResponseDTO(producto));
    }

    // 4. Filtrar por Categoria (GET)
    @GetMapping("/categoria/{categoria}")
    @Operation(summary = "Filtrar por categoría", description = "Obtiene la lista de productos que pertenecen a una categoría específica")
    public ResponseEntity<List<ProductoResponseDTO>> buscarPorCategoria(@PathVariable Categoria categoria) {
        List<Producto> productos = productoService.obtenerPorCategoria(categoria);
        List<ProductoResponseDTO> response = productos.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // 5. Actualizar producto completo (PUT)
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto completo", description = "Actualiza toda la información de un producto existente")
    public ResponseEntity<ProductoResponseDTO> actualizarProducto(@PathVariable Long id,
            @Valid @RequestBody ProductoDTO productoDTO) {
        Producto productoActualizado = productoService.actualizarProducto(id, mapToEntity(productoDTO));
        return ResponseEntity.ok(mapToResponseDTO(productoActualizado));
    }

    // 6. Actualizar solo el stock (PATCH)
    @PatchMapping("/{id}/stock")
    @Operation(summary = "Actualizar stock", description = "Modifica únicamente la cantidad de stock de un producto")
    public ResponseEntity<ProductoResponseDTO> actualizarStock(@PathVariable Long id,
            @Valid @RequestBody ActualizarStockDTO stockDTO) {
        Producto productoActualizado = productoService.actualizarStock(id, stockDTO.getStock());
        return ResponseEntity.ok(mapToResponseDTO(productoActualizado));
    }

    // 7. Eliminar producto (DELETE)
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Elimina un producto de la base de datos por su ID")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        // Verificamos si existe antes de borrar para lanzar la excepción correcta si no
        // está
        productoService.obtenerPorId(id)
                .orElseThrow(() -> new ProductoNotFoundException("Producto no encontrado con ID: " + id));

        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    // --- Métodos Privados para convertir entre Entidad y DTO ---

    private ProductoResponseDTO mapToResponseDTO(Producto producto) {
        ProductoResponseDTO dto = new ProductoResponseDTO();
        dto.setId(producto.getId());
        dto.setNombre(producto.getNombre());
        dto.setDescripcion(producto.getDescripcion());
        dto.setPrecio(producto.getPrecio());
        dto.setStock(producto.getStock());
        dto.setCategoria(producto.getCategoria());
        return dto;
    }

    private Producto mapToEntity(ProductoDTO dto) {
        Producto producto = new Producto();
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setStock(dto.getStock());
        producto.setCategoria(dto.getCategoria());
        return producto;
    }
}