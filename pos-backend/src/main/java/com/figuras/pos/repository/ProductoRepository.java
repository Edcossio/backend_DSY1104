package com.figuras.pos.repository;

import com.figuras.pos.entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, String> {

    Optional<Producto> findById(String id);

    @Query("SELECT p FROM Producto p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR LOWER(p.id) LIKE LOWER(CONCAT('%', :termino, '%'))")
    Page<Producto> buscarPorTermino(@Param("termino") String termino, Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.categoria = :categoria AND p.esProximo = false")
    List<Producto> findByCategoriaAndEsProximoFalse(@Param("categoria") String categoria);

    @Query("SELECT p FROM Producto p WHERE p.esProximo = :esProximo")
    List<Producto> findByEsProximo(@Param("esProximo") Boolean esProximo);

    @Query("SELECT p FROM Producto p WHERE p.destacado = true AND p.esProximo = false")
    List<Producto> findDestacadosDisponibles();

    @Query("SELECT p FROM Producto p WHERE p.stock <= p.stockCritico AND p.esProximo = false")
    List<Producto> findStockCritico();

    long countByEsProximoFalse();
}