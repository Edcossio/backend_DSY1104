package com.figuras.pos.repository;

import com.figuras.pos.entity.LogAuditoria;
import com.figuras.pos.entity.enums.AccionAuditoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LogAuditoriaRepository extends JpaRepository<LogAuditoria, Long> {

    Page<LogAuditoria> findByUsuarioCorreoOrderByFechaHoraDesc(String correo, Pageable pageable);

    Page<LogAuditoria> findByFechaHoraBetweenOrderByFechaHoraDesc(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    @Query("SELECT l FROM LogAuditoria l WHERE l.accion = :accion ORDER BY l.fechaHora DESC")
    List<LogAuditoria> findByAccion(@Param("accion") AccionAuditoria accion);
}