package com.figuras.pos.mapper;

import com.figuras.pos.dto.request.ProductoRequest;
import com.figuras.pos.dto.response.ProductoResponse;
import com.figuras.pos.entity.Producto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductoMapper {

    public Producto toEntity(ProductoRequest request) {
        return Producto.builder()
                .id(request.getId().toUpperCase().trim())
                .nombre(request.getNombre().trim())
                .marca(request.getMarca() != null ? request.getMarca().trim() : null)
                .precio(request.getPrecio())
                .categoria(request.getCategoria() != null ? request.getCategoria().trim() : null)
                .descripcion(request.getDescripcion())
                .imagenes(request.getImagenes() != null ? request.getImagenes() : List.of())
                .destacado(request.getDestacado() != null && request.getDestacado())
                .esProximo(request.getEsProximo() != null && request.getEsProximo())
                .llegadaEstimada(request.getLlegadaEstimada())
                .stock(request.getStock())
                .stockCritico(request.getStockCritico())
                .build();
    }

    public ProductoResponse toResponse(Producto entity) {
        return ProductoResponse.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .marca(entity.getMarca())
                .precio(entity.getPrecio())
                .categoria(entity.getCategoria())
                .descripcion(entity.getDescripcion())
                .imagenes(entity.getImagenes())
                .destacado(entity.getDestacado())
                .esProximo(entity.getEsProximo())
                .llegadaEstimada(entity.getLlegadaEstimada())
                .stock(entity.getStock())
                .stockCritico(entity.getStockCritico())
                .stockCriticoAlerta(entity.isStockCritico())
                .disponible(entity.isDisponible())
                .fechaCreacion(entity.getFechaCreacion())
                .fechaActualizacion(entity.getFechaActualizacion())
                .build();
    }

    public void updateEntity(Producto entity, ProductoRequest request) {
        entity.setNombre(request.getNombre().trim());
        entity.setMarca(request.getMarca() != null ? request.getMarca().trim() : null);
        entity.setPrecio(request.getPrecio());
        entity.setCategoria(request.getCategoria() != null ? request.getCategoria().trim() : null);
        entity.setDescripcion(request.getDescripcion());
        entity.setImagenes(request.getImagenes() != null ? request.getImagenes() : List.of());
        entity.setDestacado(request.getDestacado() != null && request.getDestacado());
        entity.setEsProximo(request.getEsProximo() != null && request.getEsProximo());
        entity.setLlegadaEstimada(request.getLlegadaEstimada());
        entity.setStock(request.getStock());
        entity.setStockCritico(request.getStockCritico());
    }
}