package com.figuras.pos.service;

import com.figuras.pos.dto.request.ProductoRequest;
import com.figuras.pos.dto.response.ProductoResponse;
import com.figuras.pos.entity.Producto;

import java.util.List;

public interface ProductoService {
    ProductoResponse crear(ProductoRequest request);
    ProductoResponse actualizar(String id, ProductoRequest request);
    void eliminar(String id);
    ProductoResponse obtenerPorId(String id);
    List<ProductoResponse> listarTodos(Boolean incluirProximos);
    List<ProductoResponse> buscar(String termino);
    List<ProductoResponse> listarPorCategoria(String categoria);
    List<ProductoResponse> listarDestacados();
    List<ProductoResponse> listarStockCritico();
    List<ProductoResponse> listarProximos();
    Producto obtenerEntidadPorId(String id);
    void descontarStock(String productoId, Integer cantidad);
    void reponerStock(String productoId, Integer cantidad);
}