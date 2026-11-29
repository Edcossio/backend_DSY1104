package com.figuras.pos.repository;

import com.figuras.pos.entity.Turno;
import com.figuras.pos.entity.enums.EstadoTurno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TurnoRepository extends JpaRepository<Turno, Long> {

    // CAMBIO: Usar findFirstByEstado para traer solo el más reciente
    Optional<Turno> findFirstByEstadoOrderByFechaAperturaDesc(EstadoTurno estado);

    Optional<Turno> findTopByOrderByFechaAperturaDesc();

    boolean existsByCajeroCorreoAndEstado(String correo, EstadoTurno estado);
}