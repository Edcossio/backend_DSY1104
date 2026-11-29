package com.figuras.pos.mapper;

import com.figuras.pos.dto.response.TurnoResponse;
import com.figuras.pos.entity.Turno;
import org.springframework.stereotype.Component;

@Component
public class TurnoMapper {

    public TurnoResponse toResponse(Turno entity) {
        return TurnoResponse.builder()
                .id(entity.getId())
                .codigoTurno(entity.getCodigoTurno())
                .cajeroCorreo(entity.getCajeroCorreo())
                .cajeroNombre(entity.getCajeroNombre())
                .montoInicial(entity.getMontoInicial())
                .estado(entity.getEstado())
                .fechaApertura(entity.getFechaApertura())
                .fechaCierre(entity.getFechaCierre())
                .montoDeclaradoCierre(entity.getMontoDeclaradoCierre())
                .diferenciaCierre(entity.getDiferenciaCierre())
                .observacionesCierre(entity.getObservacionesCierre())
                .build();
    }
}