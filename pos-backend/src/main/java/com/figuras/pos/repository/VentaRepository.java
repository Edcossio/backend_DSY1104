package com.figuras.pos.repository;

import com.figuras.pos.entity.Venta;
import com.figuras.pos.entity.enums.EstadoVenta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {

    Optional<Venta> findByFolio(String folio);

    List<Venta> findByTurnoIdOrderByFechaHoraDesc(Long turnoId);

    @Query("SELECT v FROM Venta v WHERE v.turno.id = :turnoId AND v.estado = :estado")
    List<Venta> findByTurnoIdAndEstado(@Param("turnoId") Long turnoId, @Param("estado") EstadoVenta estado);

    Page<Venta> findByFechaHoraBetweenOrderByFechaHoraDesc(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    @Query("SELECT COUNT(v) FROM Venta v WHERE v.turno.id = :turnoId AND v.estado = :estado")
    long countByTurnoIdAndEstado(@Param("turnoId") Long turnoId, @Param("estado") EstadoVenta estado);

    @Query("SELECT SUM(v.total) FROM Venta v WHERE v.turno.id = :turnoId AND v.estado = :estado")
    BigDecimal sumTotalByTurnoIdAndEstado(@Param("turnoId") Long turnoId, @Param("estado") EstadoVenta estado);
}