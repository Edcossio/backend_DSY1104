package com.figuras.pos.controller;

import com.figuras.pos.dto.request.ProductoRequest;
import com.figuras.pos.dto.response.ApiResponseDTO;
import com.figuras.pos.dto.response.ProductoResponse;
import com.figuras.pos.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productos")  // ← IMPORTANTE: /productos
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping("/public")  // ← /productos/public
    public ResponseEntity<ApiResponseDTO<List<ProductoResponse>>> listarPublicos(
            @RequestParam(required = false) Boolean incluirProximos
    ) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Productos", productoService.listarTodos(incluirProximos)));
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<ApiResponseDTO<ProductoResponse>> obtenerPublico(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Producto", productoService.obtenerPorId(id)));
    }

    @GetMapping("/public/buscar")
    public ResponseEntity<ApiResponseDTO<List<ProductoResponse>>> buscarPublico(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Resultados", productoService.buscar(q)));
    }

    @GetMapping("/public/categoria/{categoria}")
    public ResponseEntity<ApiResponseDTO<List<ProductoResponse>>> porCategoriaPublico(@PathVariable String categoria) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Productos", productoService.listarPorCategoria(categoria)));
    }

    @GetMapping("/public/destacados")
    public ResponseEntity<ApiResponseDTO<List<ProductoResponse>>> destacadosPublicos() {
        return ResponseEntity.ok(ApiResponseDTO.ok("Destacados", productoService.listarDestacados()));
    }

    @GetMapping("/public/proximos")
    public ResponseEntity<ApiResponseDTO<List<ProductoResponse>>> proximosPublicos() {
        return ResponseEntity.ok(ApiResponseDTO.ok("Próximos", productoService.listarProximos()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<ProductoResponse>> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(201).body(ApiResponseDTO.created("Producto creado", productoService.crear(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<ProductoResponse>> actualizar(@PathVariable String id, @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Producto actualizado", productoService.actualizar(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponseDTO<Void>> eliminar(@PathVariable String id) {
        productoService.eliminar(id);
        return ResponseEntity.ok(ApiResponseDTO.ok("Producto eliminado", null));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<List<ProductoResponse>>> listarTodos(
            @RequestParam(required = false) Boolean incluirProximos
    ) {
        return ResponseEntity.ok(ApiResponseDTO.ok("Productos", productoService.listarTodos(incluirProximos)));
    }

    @GetMapping("/stock-critico")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<List<ProductoResponse>>> stockCritico() {
        return ResponseEntity.ok(ApiResponseDTO.ok("Stock crítico", productoService.listarStockCritico()));
    }
}