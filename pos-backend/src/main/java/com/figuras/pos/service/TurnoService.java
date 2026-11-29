package com.figuras.pos.service;

import com.figuras.pos.dto.request.AperturaTurnoRequest;
import com.figuras.pos.dto.request.CierreTurnoRequest;
import com.figuras.pos.dto.response.TurnoResponse;
import com.figuras.pos.entity.Turno;
import com.figuras.pos.entity.enums.EstadoTurno;

public interface TurnoService {
    TurnoResponse abrirTurno(AperturaTurnoRequest request, String cajeroCorreo, String cajeroNombre);
    TurnoResponse cerrarTurno(CierreTurnoRequest request, String cajeroCorreo);
    TurnoResponse obtenerTurnoActivo();
    boolean hayTurnoAbierto();
    Turno obtenerEntidadActiva();
}