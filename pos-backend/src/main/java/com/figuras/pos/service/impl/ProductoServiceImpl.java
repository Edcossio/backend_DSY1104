package com.figuras.pos.service.impl;

import com.figuras.pos.dto.request.ProductoRequest;
import com.figuras.pos.dto.response.ProductoResponse;
import com.figuras.pos.entity.Producto;
import com.figuras.pos.exception.BusinessException;
import com.figuras.pos.exception.ResourceNotFoundException;
import com.figuras.pos.mapper.ProductoMapper;
import com.figuras.pos.repository.ProductoRepository;
import com.figuras.pos.service.ProductoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final ProductoMapper productoMapper;

    @Override
    public ProductoResponse crear(ProductoRequest request) {
        String idNormalizado = request.getId().toUpperCase().trim();

        if (productoRepository.existsById(idNormalizado)) {
            throw new BusinessException("El código de producto ya existe: " + idNormalizado);
        }

        Producto producto = productoMapper.toEntity(request);
        Producto guardado = productoRepository.save(producto);

        log.info("Producto creado: {}", guardado.getId());
        return productoMapper.toResponse(guardado);
    }

    @Override
    public ProductoResponse actualizar(String id, ProductoRequest request) {
        String idNormalizado = id.toUpperCase().trim();
        Producto producto = productoRepository.findById(idNormalizado)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));

        // No permitir cambiar el ID
        if (!request.getId().equalsIgnoreCase(idNormalizado)) {
            throw new BusinessException("No se puede cambiar el código del producto");
        }

        productoMapper.updateEntity(producto, request);
        Producto guardado = productoRepository.save(producto);

        log.info("Producto actualizado: {}", guardado.getId());
        return productoMapper.toResponse(guardado);
    }

    @Override
    public void eliminar(String id) {
        String idNormalizado = id.toUpperCase().trim();
        if (!productoRepository.existsById(idNormalizado)) {
            throw new ResourceNotFoundException("Producto no encontrado: " + id);
        }
        productoRepository.deleteById(idNormalizado);
        log.info("Producto eliminado: {}", idNormalizado);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(String id) {
        String idNormalizado = id.toUpperCase().trim();
        Producto producto = productoRepository.findById(idNormalizado)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
        return productoMapper.toResponse(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarTodos(Boolean incluirProximos) {
        if (Boolean.TRUE.equals(incluirProximos)) {
            return productoRepository.findAll().stream()
                    .map(productoMapper::toResponse)
                    .toList();
        }
        return productoRepository.findAll().stream()
                .filter(p -> !p.getEsProximo())
                .map(productoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscar(String termino) {
        return productoRepository.buscarPorTermino(termino, PageRequest.of(0, 50)).stream()
                .map(productoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarPorCategoria(String categoria) {
        return productoRepository.findByCategoriaAndEsProximoFalse(categoria).stream()
                .map(productoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarDestacados() {
        return productoRepository.findDestacadosDisponibles().stream()
                .map(productoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarStockCritico() {
        return productoRepository.findStockCritico().stream()
                .map(productoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarProximos() {
        return productoRepository.findByEsProximo(true).stream()
                .map(productoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Producto obtenerEntidadPorId(String id) {
        return productoRepository.findById(id.toUpperCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
    }

    @Override
    public void descontarStock(String productoId, Integer cantidad) {
        Producto producto = obtenerEntidadPorId(productoId);
        if (producto.getStock() < cantidad) {
            throw new BusinessException("Stock insuficiente para " + producto.getNombre() + 
                    ". Disponible: " + producto.getStock() + ", solicitado: " + cantidad);
        }
        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);
    }

    @Override
    public void reponerStock(String productoId, Integer cantidad) {
        Producto producto = obtenerEntidadPorId(productoId);
        producto.setStock(producto.getStock() + cantidad);
        productoRepository.save(producto);
    }
}